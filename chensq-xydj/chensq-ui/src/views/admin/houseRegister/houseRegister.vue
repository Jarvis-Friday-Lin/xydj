<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="业主姓名" prop="ownerName">
        <el-input v-model="queryParams.ownerName" placeholder="请输入业主姓名" clearable
                  @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="电话" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入电话" clearable @keyup.enter.native="handleQuery"/>
      </el-form-item>
      <!-- <el-form-item label="原因" prop="reason">
        <el-input v-model="queryParams.reason" placeholder="请输入原因" clearable @keyup.enter.native="handleQuery" />
      </el-form-item> -->
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <!--      <el-col :span="1.5" v-if="pageType == 1">
              <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
                v-hasPermi="['admin:houseRegister:add']">新增</el-button>
            </el-col>
            <el-col :span="1.5" v-if="pageType == 1">
              <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
                v-hasPermi="['admin:houseRegister:edit']">修改</el-button>
            </el-col>-->
      <!--      <el-col :span="1.5" v-if="pageType == 1">-->
      <!--        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"-->
      <!--          v-hasPermi="['admin:houseRegister:remove']">删除</el-button>-->
      <!--      </el-col>-->
      <!--      <el-col :span="1.5" v-if="pageType == 1">-->
      <!--        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"-->
      <!--          v-hasPermi="['admin:houseRegister:export']">导出</el-button>-->
      <!--      </el-col>-->

      <!-- 房屋审核页面---新增主通过/拒绝按钮 -->
      <!--      <el-col :span="1.5" v-if="pageType == 2">
              <el-button type="primary" plain icon="el-icon-plus" size="mini" :disabled="multiple" @click="handleApply"
                v-hasPermi="['backstage:houseRegistration:pass']">批量审核</el-button>
            </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="houseRegisterList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="小区名称" align="center" prop="homeName" :show-overflow-tooltip="true"/>
      <el-table-column label="房间号" align="center" prop="homeNum" :show-overflow-tooltip="true"/>
      <el-table-column label="业主姓名" align="center" prop="ownerName"/>
      <el-table-column label="业主电话" align="center" prop="phone"/>
      <el-table-column label="证明图片" align="center" prop="img">
        <template slot-scope="scope">
          <image-preview :src="`${baseUrl}${scope.row.img}`" :width="50" :height="50" v-if="scope.row.img"/>
        </template>
      </el-table-column>
      <el-table-column label="登记日期" align="center" prop="date" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.date, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.house_register_state" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true"/>
      <el-table-column label="审核说明" align="center" prop="reason" :show-overflow-tooltip="true"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)">查看</el-button>
          <el-dropdown size="mini" @command="(command) => handleCommand(command, scope.row)"
                       v-hasPermi="['system:user:resetPwd', 'system:user:edit']"
          >
            <el-button size="mini" type="text" icon="el-icon-d-arrow-right">更多</el-button>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="applyPass" icon="el-icon-check"
                                v-hasPermi="['admin:houseRegister:audit']"
                                v-if=" scope.row.status === 0"
              >审核成功
              </el-dropdown-item>
              <el-dropdown-item command="applyRefuse" icon="el-icon-close"
                                v-hasPermi="['admin:houseRegister:audit']"
                                v-if=" scope.row.status === 0"
              >审核失败
              </el-dropdown-item>
              <el-dropdown-item command="handleDelete" icon="el-icon-delete"
                                v-hasPermi="['admin:houseRegister:remove']" v-if="pageType === '1'"
              >删除
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
                @pagination="getList"
    />

    <!-- 添加或修改房屋登记对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body v-if="pageType == 1">
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="小区名称" prop="homeName">
          <el-input v-model="form.homeName" placeholder="请输入小区名称"/>
        </el-form-item>
        <el-form-item label="房间号" prop="homeNum">
          <el-input v-model="form.homeNum" placeholder="请输入房间号"/>
        </el-form-item>
        <el-form-item label="业主姓名" prop="ownerName">
          <el-input v-model="form.ownerName" placeholder="请输入业主姓名"/>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话"/>
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker clearable v-model="form.date" type="datetime" value-format="yyyy-MM-dd HH:mm:ss"
                          placeholder="请选择日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item label="证明图片" prop="reason">
          <el-input v-model="form.reason" placeholder="请输入原因"/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog title="房屋登记详情" :visible.sync="showDetail" width="700px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="小区名称">{{ currentView.homeName }}</el-descriptions-item>
        <el-descriptions-item label="楼栋号">{{ currentView.homeNum }}</el-descriptions-item>
        <el-descriptions-item label="业主姓名">{{ currentView.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="业主电话">{{ currentView.phone }}</el-descriptions-item>
        <el-descriptions-item label="登记日期">{{ currentView.date }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <dict-tag :options="dict.type.house_register_state" :value="currentView.status"/>
        </el-descriptions-item>
        <el-descriptions-item label="证明图片">
          <image-preview :src="`${baseUrl}${currentView.img}`" :width="150" :height="150" v-if="currentView.img"/>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentView.remark }}</el-descriptions-item>
        <el-descriptions-item label="审核说明">{{ currentView.reason }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import {
  listHouseRegister,
  getHouseRegister,
  delHouseRegister,
  addHouseRegister,
  updateHouseRegister,
  passHouseRegistration,
  refuseHouseRegistration
} from '@/api/admin/houseRegister'
import ImageUpload from '@/components/ImageUpload'
import { MessageBox } from 'element-ui'

export default {
  name: 'HouseRegister',
  dicts: ['house_register_state'],
  data() {
    return {
      baseUrl: process.env.VUE_APP_BASE_API,
      // 按钮loading
      buttonLoading: false,
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 房屋登记表格数据
      houseRegisterList: [],
      // 弹出层标题
      title: '',
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        ownerName: undefined,
        phone: undefined,
        status: undefined,
        statusList: []
      },
      // 表单参数
      form: {},
      // 表单校验
      pageType: '',
      rules: {
        homeName: [{
          required: true,
          message: '小区名称不能为空',
          trigger: 'blur'
        }]
      },
      showDetail:false,
      currentView: {}
    }
  },
  created() {
    this.pageType = this.$route.query.pagetype
    if (this.pageType === '2') {
      this.queryParams.status = 0
    }
    this.getList()
  },
  methods: {
    /** 查询房屋登记列表 */
    getList() {
      this.loading = true
      listHouseRegister(this.queryParams).then(response => {
        this.houseRegisterList = response.rows
        this.total = response.total
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.form = {
        id: undefined,
        homeName: undefined,
        homeNum: undefined,
        ownerName: undefined,
        phone: undefined,
        date: undefined,
        status: undefined,
        remark: undefined,
        reason: undefined,
        createTime: undefined,
        updateTime: undefined,
        updateBy: undefined,
        createBy: undefined
      }
      this.resetForm('form')
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '添加房屋登记'
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true
      this.reset()
      const id = row.id || this.ids
      getHouseRegister(id).then(response => {
        this.loading = false
        this.form = response.data
        this.open = true
        this.title = '修改房屋登记'
      })
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs['form'].validate(valid => {
        if (valid) {
          this.buttonLoading = true
          if (this.form.id != null) {
            updateHouseRegister(this.form).then(response => {
              this.$modal.msgSuccess('修改成功')
              this.open = false
              this.getList()
            }).finally(() => {
              this.buttonLoading = false
            })
          } else {
            addHouseRegister(this.form).then(response => {
              this.$modal.msgSuccess('新增成功')
              this.open = false
              this.getList()
            }).finally(() => {
              this.buttonLoading = false
            })
          }
        }
      })
    },
    // 审核通过按钮操作
    applyPass(row) {
      if (row.id && row.status === 0) {
        const params = {
          id: row.id,
          reason: '审核通过',
          status: 1
        }
        updateHouseRegister(params).then(response => {
          this.$modal.msgSuccess('操作成功')
          this.getList()
        })
      }
    },
    // 拒绝审核按钮操作
    applyRefuse(row) {
      if (row.id && row.status === 0) {
        const data = {
          id: row.id,
          status: 2
        }
        MessageBox.prompt('审核不通过原因', '系统提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }).then(({ value }) => {
          data.reason = value
          updateHouseRegister(data).then(response => {
            this.$modal.msgSuccess('操作成功')
            this.getList()
          })
        }).catch(() => {
        })
      }
    },

    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids
      this.$modal.confirm('是否确认删除房屋登记编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true
        return delHouseRegister(ids)
      }).then(() => {
        this.loading = false
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {
      }).finally(() => {
        this.loading = false
      })
    },
    handleCommand(command, row) {
      switch (command) {
        case 'handleDelete':
          this.handleDelete(row)
          break
        case 'applyPass':
          this.applyPass(row)
          break
        case 'applyRefuse':
          this.applyRefuse(row)
          break
        default:
          break
      }
    },
    handleView(row) {
      this.currentView = row
      this.showDetail = true
    },
    /** 导出按钮操作 */
    // handleExport() {
    //   this.download('admin/houseRegister/export', {
    //     ...this.queryParams
    //   }, `houseRegister_${new Date().getTime()}.xlsx`)
    // }
    handleApply() {

    }
  }
}

</script>
