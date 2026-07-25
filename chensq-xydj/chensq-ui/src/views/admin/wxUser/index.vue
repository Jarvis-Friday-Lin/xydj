<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="微信昵称" prop="nickName">
        <el-input v-model="queryParams.nickName" placeholder="请输入业主姓名" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="手机号码" prop="phonenumber">
        <el-input v-model="queryParams.phonenumber" placeholder="请输入电话" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>
    <el-table v-loading="loading" :data="wxUserList" >
      <el-table-column label="用户id" prop="id" width="200" align="center" :show-overflow-tooltip="true"/>
      <el-table-column label="微信昵称" align="center" prop="nickName" width="150" :show-overflow-tooltip="true"/>
      <el-table-column label="性别" align="center" prop="sex"  width="50">
        <template slot-scope="scope">
          <span v-if="scope.row.sex === '0'">男</span>
          <span v-else-if="scope.row.sex === '1'">女</span>
          <span v-else>未知</span>
        </template>
      </el-table-column>
      <el-table-column label="头像" align="center" prop="avatarUrl" width="100">
        <template slot-scope="scope">
          <image-preview :src="`${baseUrl}${scope.row.avatarUrl}`" :width="50" :height="50" v-if="scope.row.avatarUrl"/>
        </template>
      </el-table-column>
      <el-table-column label="手机号码" align="center" prop="phonenumber" width="120"/>
      <el-table-column label="类型" align="center" prop="type" width="100">
        <template slot-scope="scope">
          <el-tag type="danger" v-if="scope.row.type === 1">后台用户</el-tag>
          <el-tag v-else>普通用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="所属部门" align="center" :show-overflow-tooltip="true" v-if="pageType === '2'">
        <template slot-scope="scope">
          <spna v-if="scope.row.dept">{{ scope.row.dept.deptName || "" }}</spna>
        </template>
      </el-table-column>
      <el-table-column label="注册日期" align="center" prop="createTime" :show-overflow-tooltip="true"/>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.status"
            active-color="#13ce66"
            inactive-color="#ff4949"
            active-value="0"
            inactive-value="1"
            @change="statusChange(scope.row)"
          >
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <template v-if="scope.row.type === 0">
            <el-button size="mini" type="text" icon="el-icon-refresh" @click="handleUpdate(scope.row, true)">转为后台用户</el-button>
          </template>
          <template v-else-if="scope.row.type === 1">
            <el-button size="mini" type="text" icon="el-icon-refresh" @click="handleUpdate(scope.row, false)">转为普通用户</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
                @pagination="getList" />

    <el-dialog title="选择用户所属部门" :visible.sync="open" width="500px" append-to-body>
      <treeselect v-model="currentRow.deptId" :options="deptOptions" :show-count="true" placeholder="请选择归属部门" />
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="handleSubmit">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listWxUser, updateWxUser } from '@/api/admin/wxUser'
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import { deptTreeSelect } from '@/api/system/user'
export default {
  name: "WxUser",
  components:{
    Treeselect
  },
  data() {
    return{
      baseUrl: process.env.VUE_APP_BASE_API,
      // 遮罩层
      loading: true,
      // 按钮loading
      buttonLoading: false,
      showSearch: true,
      // 总条数
      total: 0,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        nickName: undefined,
        phonenumber: undefined,
      },
      pageType: '',
      wxUserList:[],
      // 部门树选项
      deptOptions: undefined,
      currentRow: {
        deptId: undefined
      },
      open: false,
    }
  },
  created() {
    this.pageType = this.$route.query.pagetype
    if (this.pageType === '2'){
      this.queryParams.type = 1
    }
    this.getList();
    this.getDeptTree();
  },
  methods:{
    getList(){
      this.loading = true;
      listWxUser(this.queryParams).then(response => {
        this.wxUserList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    getDeptTree() {
      deptTreeSelect().then(response => {
        this.deptOptions = response.data;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    handleUpdate(row , flag){
      this.currentRow = {}
      this.currentRow.id = row.id
      if (flag){
        this.currentRow.type = 1
        this.open = true
      }else {
        this.currentRow.type = 0
        this.$modal.confirm(`设置用户:${row.nickName}，为普通用户？`).then(() =>{
          this.handleSubmit()
        })
      }
      console.log('用户转换')
    },
    handleSubmit(){
      if (this.currentRow && this.currentRow.id){
        if (this.currentRow.type === 1 && !this.currentRow.deptId){
          this.$modal.msgError("请选择部门");
          return
        }
        updateWxUser(this.currentRow).then(res => {
          this.$modal.msgSuccess("操作成功");
          this.open = false;
          this.getList();
        })
      }
    },
     statusChange(val){
      if (!val.id) return
      const data = {
        id: val.id,
        status: val.status
      }
      this.loading = true
      updateWxUser(data).then(res => {
        this.$modal.msgSuccess("操作成功");
        this.getList();
      }).finally(() => {
        this.loading = false
      })
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
  }
}
</script>
