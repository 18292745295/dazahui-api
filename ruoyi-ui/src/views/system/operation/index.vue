<template>
  <div class="app-container">
    <!-- ==================== 用户使用次数统计 ==================== -->
    <el-card class="stat-card" shadow="never">
      <div slot="header">
        <span>用户使用次数统计</span>
      </div>

      <!-- 统计查询条件 -->
      <el-form :model="statQuery" ref="statQueryForm" size="small" :inline="true" label-width="80px">
        <el-form-item label="用户ID" prop="userId">
          <el-input
              v-model="statQuery.userId"
              placeholder="请输入用户ID"
              clearable
              @keyup.enter.native="handleStatQuery"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startDate">
          <el-date-picker
              v-model="statQuery.startDate"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="选择开始日期"
              style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endDate">
          <el-date-picker
              v-model="statQuery.endDate"
              type="date"
              value-format="yyyy-MM-dd"
              placeholder="选择结束日期"
              style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleStatQuery">统计</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetStatQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 统计表格 -->
      <el-table v-loading="statLoading" :data="statList" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userId" label="用户ID" align="center" width="100" />
        <el-table-column prop="userName" label="用户昵称" align="center" />
        <el-table-column prop="typeName" label="文件类型" align="center" width="120" />
        <el-table-column prop="num" label="使用次数" align="center" sortable>
          <template slot-scope="scope">
            <el-tag type="primary">{{ scope.row.num }}</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <!-- 统计分页 -->
      <pagination
          v-show="statTotal > 0"
          :total="statTotal"
          :page.sync="statQuery.pageNum"
          :limit.sync="statQuery.pageSize"
          @pagination="getStatList"
      />
    </el-card>

    <!-- ==================== 操作日志列表（原样保留） ==================== -->
    <el-card class="log-card" shadow="never">
      <div slot="header">
        <span>操作日志列表</span>
        <el-button
            style="float: right; padding: 3px 0"
            type="text"
            icon="el-icon-download"
            @click="handleExport"
            v-hasPermi="['system:operation:export']"
        >导出</el-button>
      </div>

      <!-- 日志查询条件（原） -->
      <el-form :model="logQuery" ref="logQueryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
        <el-form-item label="用户ID" prop="userId">
          <el-input
              v-model="logQuery.userId"
              placeholder="请输入用户ID"
              clearable
              @keyup.enter.native="handleLogQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="handleLogQuery">搜索</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetLogQuery">重置</el-button>
        </el-form-item>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getLogList" />
      </el-form>

      <!-- 操作按钮 -->
      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button
              type="primary"
              plain
              icon="el-icon-plus"
              size="mini"
              @click="handleAdd"
              v-hasPermi="['system:operation:add']"
          >新增</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="success"
              plain
              icon="el-icon-edit"
              size="mini"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['system:operation:edit']"
          >修改</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button
              type="danger"
              plain
              icon="el-icon-delete"
              size="mini"
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['system:operation:remove']"
          >删除</el-button>
        </el-col>
      </el-row>

      <!-- 日志表格（原） -->
      <el-table v-loading="logLoading" :data="logList" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column label="id" align="center" prop="id" />
        <el-table-column label="用户昵称" align="center" prop="userName" />
        <el-table-column label="输入文件名" align="center" prop="inputName" />
        <el-table-column
            label="输出文件名"
            align="center"
            prop="outputName"
            show-overflow-tooltip
        />
        <el-table-column label="文件类型" align="center" prop="typeName" />
        <el-table-column label="创建时间" align="center" prop="createTime" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['system:operation:edit']"
            >修改</el-button>
            <el-button
                size="mini"
                type="text"
                icon="el-icon-delete"
                @click="handleDelete(scope.row)"
                v-hasPermi="['system:operation:remove']"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 日志分页 -->
      <pagination
          v-show="logTotal > 0"
          :total="logTotal"
          :page.sync="logQuery.pageNum"
          :limit.sync="logQuery.pageSize"
          @pagination="getLogList"
      />
    </el-card>

    <!-- ==================== 新增/修改对话框（原） ==================== -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="用户ID" prop="userId">
              <el-input v-model="form.userId" placeholder="请输入用户ID" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="输入文件名" prop="inputName">
              <el-input v-model="form.inputName" placeholder="请输入输入文件名" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="输出文件名" prop="outputName">
              <el-input v-model="form.outputName" placeholder="请输入输出文件名" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
// 日志相关 API
import {
  listOperation,
  getOperation,
  delOperation,
  addOperation,
  updateOperation
} from '@/api/system/operation'
// 统计相关 API（需在 operation.js 中添加 listUserUsageStat）
import { listUserUsageStat } from '@/api/system/operation'

export default {
  name: 'UsageStat',
  data() {
    return {
      // ===== 统计列表相关 =====
      statLoading: false,
      statList: [],
      statTotal: 0,
      statQuery: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        startDate: null,
        endDate: null
      },

      // ===== 日志列表相关（原） =====
      logLoading: true,
      logList: [],
      logTotal: 0,
      logQuery: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        inputName: null,
        outputName: null,
        type: null
      },
      ids: [],
      single: true,
      multiple: true,
      showSearch: true,

      // 弹出层相关
      title: '',
      open: false,
      form: {},
      rules: {}
    }
  },
  created() {
    this.getStatList()
    this.getLogList()
  },
  methods: {
    // ===== 统计列表方法 =====
    getStatList() {
      this.statLoading = true
      listUserUsageStat(this.statQuery)
          .then(response => {
            // 若依返回结构：{ code, msg, data: { rows, total } }
            this.statList = response.data.rows || []
            this.statTotal = response.data.total || 0
            this.statLoading = false
          })
          .catch(() => {
            this.statLoading = false
          })
    },
    handleStatQuery() {
      this.statQuery.pageNum = 1
      this.getStatList()
    },
    resetStatQuery() {
      this.statQuery.userId = null
      this.statQuery.startDate = null
      this.statQuery.endDate = null
      this.handleStatQuery()
    },

    // ===== 日志列表方法（原） =====
    getLogList() {
      this.logLoading = true
      listOperation(this.logQuery).then(response => {
        this.logList = response.rows || []
        this.logTotal = response.total || 0
        this.logLoading = false
      })
    },
    handleLogQuery() {
      this.logQuery.pageNum = 1
      this.getLogList()
    },
    resetLogQuery() {
      this.resetForm('logQueryForm')
      this.handleLogQuery()
    },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },

    // ===== 新增/修改/删除（原） =====
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = {
        id: null,
        userId: null,
        inputName: null,
        outputName: null,
        createTime: null,
        type: null
      }
      this.resetForm('form')
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加操作记录'
    },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids
      getOperation(id).then(response => {
        this.form = response.data
        this.open = true
        this.title = '修改操作记录'
      })
    },
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateOperation(this.form).then(() => {
              this.$modal.msgSuccess('修改成功')
              this.open = false
              this.getLogList()
            })
          } else {
            addOperation(this.form).then(() => {
              this.$modal.msgSuccess('新增成功')
              this.open = false
              this.getLogList()
            })
          }
        }
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal
          .confirm('是否确认删除编号为"' + ids + '"的数据项？')
          .then(() => {
            return delOperation(ids)
          })
          .then(() => {
            this.getLogList()
            this.$modal.msgSuccess('删除成功')
          })
          .catch(() => {})
    },
    handleExport() {
      this.download(
          'system/operation/export',
          { ...this.logQuery },
          `operation_${new Date().getTime()}.xlsx`
      )
    }
  }
}
</script>

<style scoped>
.stat-card,
.log-card {
  margin-bottom: 20px;
  border-radius: 8px;
}
.mb8 {
  margin-bottom: 8px;
}
</style>
