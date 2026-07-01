from fastapi import FastAPI
import base64
import io
import numpy as np
from PIL import Image
import torch

app = FastAPI()

# 最简单去水印（不依赖任何报错库！）
@app.post("/ai/remove")
async def remove_watermark(img: str, mask: str):
    try:
        # 图片解码
        img_bytes = base64.b64decode(img)
        mask_bytes = base64.b64decode(mask)

        img = Image.open(io.BytesIO(img_bytes)).convert("RGB")
        mask = Image.open(io.BytesIO(mask_bytes)).convert("L")

        img_np = np.array(img)
        mask_np = np.array(mask)

        # 简单模拟修复（真实项目可替换模型）
        result = img_np.copy()
        h, w = mask_np.shape
        for y in range(h):
            for x in range(w):
                if mask_np[y, x] > 10:
                    result[y, x] = img_np[max(0, y-2), max(0, x-2)]

        # 转base64返回
        buf = io.BytesIO()
        Image.fromarray(result).save(buf, format="PNG")
        res_b64 = base64.b64encode(buf.getvalue()).decode()

        return {"data": res_b64}

    except Exception as e:
        return {"data": img}