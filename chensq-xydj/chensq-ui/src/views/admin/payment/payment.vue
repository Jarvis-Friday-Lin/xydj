<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="客户名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入客户名称" clearable/>
      </el-form-item>
      <el-form-item label="小区" prop="cmyId">
        <el-select v-model="queryParams.cmyId" placeholder="请选择小区">
          <el-option
            v-for="item in communityList"
            :key="item.communityId"
            :label="item.communityName"
            :value="item.communityId"
          >
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
<!--      <el-col :span="1.5">-->
<!--        <el-button type="info"-->
<!--                   plain-->
<!--                   icon="el-icon-upload2"-->
<!--                   size="mini"-->
<!--                   @click="handleImport"-->
<!--        >导入-->
<!--        </el-button>-->
<!--      </el-col>-->
<!--      <el-col :span="1.5">-->
<!--        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport">导出</el-button>-->
<!--      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="userList">
      <el-table-column label="小区名称" align="center" prop="cmyId" width="150" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          {{ scope.row.obj.communityName || '' }}
        </template>
      </el-table-column>
      <el-table-column label="客户名称" align="center" prop="name"  width="150" :show-overflow-tooltip="true"/>
      <el-table-column label="联系方式" align="center" prop="phone" width="150" :show-overflow-tooltip="true"/>
      <el-table-column :label="`${new Date().getFullYear()}年${i}月份`" align="center" width="120"
                       :show-overflow-tooltip="true" v-for="i in month" :key="i"
      >
        <template slot-scope="scope">
          <div v-if="scope.row.payment && scope.row.payment.payMonth[i-1]" style="color: #00afff"  @click="handleView(scope.row.payment.payMonth[i-1].record)">
            {{ scope.row.payment.payMonth[i-1].price || '' }}
            <i class="el-icon-view" ></i>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handlePayment(scope.row)">缴费记录</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
                @pagination="getList"
    />

    <!-- 添加或修改房屋登记对话框 -->
    <el-dialog title="当月缴费记录" :visible.sync="open" width="500px" append-to-body>
      <el-table v-loading="payLoading" :data="payList" height="300">
        <el-table-column label="类型" align="center" prop="type" width="150" :show-overflow-tooltip="true"/>
        <el-table-column label="缴费金额" align="center" prop="price" :show-overflow-tooltip="true"/>
        <el-table-column label="缴费时间" align="center" prop="payDate" :show-overflow-tooltip="true"/>
      </el-table>
    </el-dialog>

    <!-- 用户导入对话框 -->
    <el-dialog :title="upload.title" :visible.sync="upload.open" width="400px" append-to-body>
      <el-upload
        ref="upload"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip text-center" slot="tip">
          <div class="el-upload__tip" slot="tip">
            <el-checkbox v-model="upload.updateSupport"/>
            是否更新已经存在的用户数据
          </div>
          <span>仅允许导入xls、xlsx格式文件。</span>
          <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
                   @click="importTemplate"
          >下载模板
          </el-link>
        </div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFileForm">确 定</el-button>
        <el-button @click="upload.open = false">取 消</el-button>
      </div>
    </el-dialog>
    <payment-com ref="paymentDig"></payment-com>
  </div>
</template>

<script>
import {
  listUser,
} from '@/api/admin/communityUser'
import { getToken } from '@/utils/auth'
import { listByDeptId } from '@/api/admin/community'
import paymentCom from '@/views/admin/payment/paymentCom.vue'

export default {
  name: 'CommunityUser',
  components: { paymentCom },
  data() {
    return {
      month: new Date().getMonth()+1,
      // 按钮loading
      buttonLoading: false,
      // 遮罩层
      loading: false,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 小区业主表格数据
      userList: [],
      // 是否显示弹出层
      open: false,
      payLoading: false,
      payList:[],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: undefined
      },
      communityList: [],
      ldList: [],
      // 用户导入参数
      upload: {
        // 是否显示弹出层（用户导入）
        open: false,
        // 弹出层标题（用户导入）
        title: '',
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: 'Bearer ' + getToken() },
        // 上传的地址
        url: process.env.VUE_APP_BASE_API + '/admin/community/user/importData'
      }
    }
  },
  created() {
    this.getCommunityList()
    if (this.$route.query.id) {
      console.log('路由参数》》》', this.$route.query.id)
      this.queryParams.cmyId = this.$route.query.id
      this.getList()
    }
  },
  methods: {
    /** 查询房屋登记列表 */
    getList() {
      this.loading = true
      listUser(this.queryParams).then(response => {
        this.userList = response.rows
        this.clPayment()
        this.total = response.total
        this.loading = false
      })
    },
    getCommunityList() {
      listByDeptId().then(res => {
        this.communityList = res.data
      })
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },

    /** 搜索按钮操作 */
    handleQuery() {
      if (!this.queryParams.cmyId) {
        this.$modal.msgError('请选择小区')
        return
      }
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm('queryForm')
      this.handleQuery()
    },
    /** 导出按钮操作 */
    handleExport() {
      if (!this.queryParams.cmyId) {
        this.$modal.msgError('请选择小区')
        return
      }
      this.download('admin/community/user/export', {
        ...this.queryParams
      }, `小区人员表.xlsx`)
    },
    /** 导入按钮操作 */
    handleImport() {
      this.upload.title = '客户导入'
      this.upload.open = true
    },
    /** 下载模板操作 */
    importTemplate() {
      this.download('admin/community/user/importTemplate', {}, `小区人员导入模板.xlsx`)
    },
    // 文件上传中处理
    handleFileUploadProgress(event, file, fileList) {
      this.upload.isUploading = true
    },
    // 文件上传成功处理
    handleFileSuccess(response, file, fileList) {
      this.upload.open = false
      this.upload.isUploading = false
      this.$refs.upload.clearFiles()
      this.$alert('<div style=\'overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;\'>' + response.msg + '</div>', '导入结果', { dangerouslyUseHTMLString: true })
      this.getList()
    },
    // 提交上传文件
    submitFileForm() {
      this.$refs.upload.submit()
    },
    clPayment(){
      if (this.userList && this.userList.length > 0){
        this.userList.forEach(item => {
          if (item.payment&& item.payment.record && item.payment.record.length > 0){
            item.payment.record.forEach(item2 => {
              try {
                const month = new Date(item2.payDate).getMonth()
                if (!item.payment.payMonth){
                  item.payment.payMonth = []
                }
                if (!item.payment.payMonth[month])
                {
                  item.payment.payMonth[month] = {
                    record: [],
                    price: 0
                  }
                }
                console.log('item.price>>>',item2.price)
                console.log('payMonth[month].price>>>',item.payment.payMonth[month].price)
                item.payment.payMonth[month].price += item2.price
                item.payment.payMonth[month].record.push(item2)
              }catch (e){
                console.log('e>>>',e)
              }
            })
          }
        })
        console.log('userList>>>',this.userList)
      }
    },
    handleView(list){
      if (list && list.length > 0){
        this.payList = list
        this.open = true
      }
    },
    handlePayment(row){
      if (row){
        console.log('child>>>',this.$refs.paymentDig)
        this.$refs.paymentDig.open(row)
      }
    }
  }
}

</script>
