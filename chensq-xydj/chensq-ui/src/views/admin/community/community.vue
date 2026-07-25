<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="小区名称" prop="communityName">
        <el-input v-model="queryParams.communityName" placeholder="请输入小区名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="communityState">
        <el-input v-model="queryParams.communityState" placeholder="请输入状态" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:community:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:community:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:community:remove']">删除</el-button>
      </el-col>
<!--      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['admin:community:export']">导出</el-button>
      </el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="communityList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="小区名称" align="center" prop="communityName" width="200" :show-overflow-tooltip="true" />
      <el-table-column label="小区地址" align="center" prop="communityAddress" width="300" :show-overflow-tooltip="true"/>
      <el-table-column label="排序" align="center" prop="sort" width="50"/>
      <el-table-column label="管理部门" align="center" prop="deptId" :formatter="deptFormart" :show-overflow-tooltip="true"/>
      <el-table-column label="状态" align="center" prop="communityState" width="50">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.communityState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value="0"
            :inactive-value="1"
            @change="stateChange(scope.row)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column label="管理" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-office-building" @click="openOpt(scope.row,0)"
                     v-hasPermi="['admin:community:edit']">楼栋管理</el-button>
          <el-button size="mini" type="text" icon="el-icon-user" @click="toUserList(scope.row)"
                     v-hasPermi="['admin:community:remove']">人员管理</el-button>
          <el-button size="mini" type="text" icon="el-icon-user" @click="openOpt(scope.row, 2)"
                     v-hasPermi="['admin:community:remove']">客服管理</el-button>
          <el-button size="mini" type="text" icon="el-icon-user" @click="openOpt(scope.row,1)"
                     v-hasPermi="['admin:community:pay']">缴费管理</el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:community:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['admin:community:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改小区对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="小区名称" prop="communityName">
          <el-input v-model="form.communityName" placeholder="请输入小区名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input v-model="form.sort" placeholder="请输入小区顺序" />
        </el-form-item>
        <el-form-item label="管理部门" prop="deptId">
          <treeselect v-model="form.deptId" :options="deptOptions" :show-count="true" placeholder="请选择归属部门" />
        </el-form-item>
        <el-form-item label="小区地址" prop="communityAddress">
          <el-button @click="showMap">{{ form.communityAddress || '请选择地址' }}</el-button>
          <baidu-map ref="bmapAddressSelect" :mapId="mapId" @confirmMapAddress="confirmMapAddress" :lat="defLat"
            :lng="defLng"></baidu-map>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 管理楼栋列表 -->
    <el-dialog title="楼栋管理" :visible.sync="louOpen" width="700px" append-to-body>
      <el-table :data="louList" style="width: 100%">
        <el-table-column label="ID" align="center">
          <template slot-scope="scope">
            <el-input-number v-model="scope.row.id" placeholder="请输入标识ID" controls-position="right" :min="0" :max="99999999" v-if="scope.$index === editIndex" />
            <span v-else>{{ scope.row.id }}</span>
          </template>
        </el-table-column>
        <el-table-column label="楼栋号" align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.name" placeholder="请输入楼栋名称" v-if="scope.$index === editIndex" />
            <span v-else>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column align="right" width="100">
          <template slot="header" slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleAddOpt(0)">添 加</el-button>
          </template>
          <template slot-scope="scope">
            <el-button
              size="mini"
              v-if="scope.$index === editIndex"
              @click="handleConLou(scope.$index)">确定</el-button>
            <el-button
              size="mini"
              v-else
              @click="editIndex= scope.$index">编辑</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelOpt(scope.$index, 0)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitOpt(0)">确 定</el-button>
        <el-button @click="cancelOpt(0)">取 消</el-button>
      </div>
    </el-dialog>
    <!-- 缴费二维码 -->
    <el-dialog title="缴费管理" :visible.sync="payOpen" width="700px" append-to-body>
      <el-table :data="form.payList" style="width: 100%">
        <el-table-column label="缴费类型" align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.name" placeholder="请输入缴费类型" v-if="scope.$index === editIndex0" />
            <span v-else>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column label="缴费二维码" align="center">
          <template slot-scope="scope">
            <image-upload :value="scope.row.img" @input="imgCall" :limit="1" :fileSize="20" v-if="scope.$index === editIndex0" :is-show-tip="false"/>
            <image-preview :src="`${baseUrl}${scope.row.img}`" :width="50" :height="50" v-else/>
          </template>
        </el-table-column>
        <el-table-column align="right" width="100">
          <template slot="header" slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleAddOpt(1)">添 加</el-button>
          </template>
          <template slot-scope="scope">
            <el-button
              size="mini"
              v-if="scope.$index === editIndex0"
              @click="editIndex0 = -1">确定</el-button>
            <el-button
              size="mini"
              v-else
              @click="editIndex0= scope.$index">编辑</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelOpt(scope.$index, 1)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitOpt(1)">确 定</el-button>
        <el-button @click="cancelOpt(1)">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog title="客服管理" :visible.sync="linkOpen" width="700px" append-to-body>
      <el-table :data="form.linkList" style="width: 100%">
        <el-table-column label="客服" align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.name" placeholder="请输入客服名称" v-if="scope.$index === editIndex1" />
            <span v-else>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column label="联系方式" align="center">
          <template slot-scope="scope">
            <el-input v-model="scope.row.link" placeholder="请输入联系方式" v-if="scope.$index === editIndex1" />
            <span v-else>{{ scope.row.link }}</span>
          </template>
        </el-table-column>
        <el-table-column align="right" width="100">
          <template slot="header" slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleAddOpt(2)">添 加</el-button>
          </template>
          <template slot-scope="scope">
            <el-button
              size="mini"
              v-if="scope.$index === editIndex1"
              @click="editIndex1 = -1">确定</el-button>
            <el-button
              size="mini"
              v-else
              @click="editIndex1= scope.$index">编辑</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelOpt(scope.$index, 2)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitOpt(2)">确 定</el-button>
        <el-button @click="cancelOpt(2)">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import {
  listCommunity,
  getCommunity,
  delCommunity,
  addCommunity,
  updateCommunity,
  updateOpt
} from '@/api/admin/community'
import BaiduMap from "@/components/BaiduMap";
import Treeselect from "@riophae/vue-treeselect";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
import { deptTreeSelect } from '@/api/system/user'

export default {
  name: "Community",
  components:{
    Treeselect,
    BaiduMap,
  },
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
      // 小区表格数据
      communityList: [],
      // 部门树选项
      deptOptions: undefined,
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        communityName: undefined,
        communityState: undefined,
        communityLng: undefined,
        communityLat: undefined,
        communityAddress: undefined,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        communityName: [{
          required: true,
          message: "小区名称不能为空",
          trigger: "blur"
        }],
        communityLng: [{
          required: true,
          message: "请选择地址",
          trigger: "blur"
        }],
        communityLat: [{
          required: true,
          message: "请选择地址",
          trigger: "blur"
        }],
        communityAddress: [{
          required: true,
          message: "请选择地址",
          trigger: "blur"
        }],
      },
      defLat: undefined,
      defLng: undefined,
      mapId: "community-map",

      louOpen: false, //楼栋管理
      editIndex: -1,
      louList: [],

      linkOpen: false, //客服呼叫管理
      editIndex1: -1,

      payOpen: false, // 缴费二维码弹窗
      editIndex0: -1,

    };
  },
  async created() {
    this.loading = true;
    await this.getList();
    await this.getDeptTree();
    this.loading = false;
  },

  methods: {
    /** 查询小区列表 */
    getList() {
      this.loading = true;
      listCommunity(this.queryParams).then(response => {
        this.communityList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        communityId: undefined,
        communityName: undefined,
        communityState: undefined,
        communityLng: undefined,
        communityLat: undefined,
        deptId: undefined,
        sort: undefined,
        payList: [],
        linkList: [],
        communityAddress: undefined,
        createBy: undefined,
        createTime: undefined,
        updateBy: undefined,
        updateTime: undefined
      };
      this.resetForm("form");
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
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.communityId)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加小区";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const communityId = row.communityId || this.ids
      getCommunity(communityId).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改小区";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.communityId != null) {
            updateCommunity(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          }
          else {
            addCommunity(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const communityIds = row.communityId || this.ids;
      this.$modal.confirm('是否确认删除小区编号为"' + communityIds + '"的数据项？').then(() => {
        this.loading = true;
        return delCommunity(communityIds);
      }).then(() => {
        this.loading = false;
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { }).finally(() => {
        this.loading = false;
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('admin/community/export', {
        ...this.queryParams
      }, `community_${new Date().getTime()}.xlsx`)
    },
    // 确认

    showMap() {
      let lat = parseFloat(this.form.communityLat);
      let lng = parseFloat(this.form.communityLng);
      if(!lat){
        lat = undefined;
      }
      if(!lng){
        lng = undefined;
      }
      this.defLat = lat;
      this.defLng = lng;
      this.$refs.bmapAddressSelect.show();
    },
    /** 确认地图地址 */
    confirmMapAddress(addressInfo) {
      console.log("选择地址", addressInfo) // 获取到选点的地址和经纬度
      const { address, addressName, city, district, latitude, longitude, province } = addressInfo;
      if (province == city) {
        this.form.communityAddress = city + district + address;
      } else {
        this.form.communityAddress = province + city + district + address;

      }
      // this.form.addressName = addressName;
      this.form.communityLat = latitude;
      this.form.communityLng = longitude;
    },
    async getDeptTree() {
      await deptTreeSelect().then(response => {
        this.deptOptions = response.data;
      });
    },
    deptFormart(row){
      if (this.deptOptions){
        const res = this.findDept(this.deptOptions,row.deptId)
        if (res){
          return res.label
        }
      }
      return ""

    },
    findDept(list,id){
      let res = list.find(item => item.id === id)
      if (res) return res
      list.forEach((item,index) => {
        if (item.children && item.children.length >0){
          const res2 = this.findDept(item.children, id)
          if (res2){
            res = res2
            return res
          }
        }
      })
      return res
    },
    stateChange(val){
      updateCommunity(val).then(response => {
        this.$modal.msgSuccess("操作成功");
        this.getList();
      }).finally(() => {
        this.buttonLoading = false;
      });
    },
    async openOpt(row, flag){
      this.reset();
      const communityId = row.communityId
      const res = await getCommunity(communityId)
      this.form = res.data
      if (flag === 0)
      {
        this.editIndex = -1
        if (!this.form.numObjs){
          this.louList = []
        }else {
          this.louList = []
          Object.keys(this.form.numObjs).forEach(item => {
            this.louList.push({id: item, name: this.form.numObjs[item]})
          })
        }
        this.louOpen = true
      }
      if (flag === 1){
        this.editIndex0 = -1
        this.payOpen = true
      }
      if (flag === 2){
        this.editIndex1 = -1
        this.linkOpen = true
      }
    },
    handleAddOpt(flag){
      if (flag === 0){
        this.louList.push({id: 0, name: ''})
        this.editIndex = this.louList.length -1
      }else if(flag === 1){
        if (!this.form.payList){
          this.form.payList = []
        }
        this.form.payList.push({name:'', img:''})
        this.editIndex0 = this.form.payList.length -1
      }else if (flag === 2){
        if (!this.form.linkList){
          this.form.linkList = []
        }
        this.form.linkList.push({name:'', link:''})
        this.editIndex1 = this.form.linkList.length -1
      }

    },
    handleConLou(index){
      if (this.repeatVerify()){
        this.editIndex = -1
      }
    },
    repeatVerify(){
      if (this.louList.length > 0){
        for (let i = 0; i < this.louList.length; i++) {
          const item = this.louList[i]
          for (let j = 0; j < this.louList.length; j++) {
            const jtem = this.louList[j]
            if (item.id === jtem.id && i !== j){
              this.$modal.msgError("ID不能相同");
              return false
            }
          }
        }
      }
      return true
    },
    handleDelOpt(index, flag){
      if (flag === 0){
        this.louList.splice(index,1)
      }else if (flag === 1){
        this.form.payList.splice(index,1)
      }else if(flag === 2){
        this.form.linkList.splice(index,1)
      }
    },
    submitOpt(flag){
      const data = {
        communityId: this.form.communityId,
      }
      if (flag === 0){
        if (!this.repeatVerify()){
          return
        }
        data.numObjs= {}
        this.louList.forEach(item => {
          data.numObjs[item.id] = item.name
        })
        console.log('楼栋管理')
      }
      if (flag === 1){
        console.log('缴费')
        data.payList = this.form.payList
      }
      if (flag === 2){
        console.log('客服')
        data.linkList = this.form.linkList
      }
      updateOpt(flag,data).then(res => {
        this.$modal.msgSuccess("操作成功");
        this.cancelOpt(flag)
      })
    },
    cancelOpt(flag){
      console.log('取消》》》》',flag)
      if (flag === 0){
        this.louOpen = false
        this.louList = []
      }
      if (flag === 1){
        this.payOpen = false
      }
      if (flag === 2){
        this.linkOpen = false
      }
      this.reset()
    },
    toUserList(row){
      const id = row.communityId
      this.$router.push({ path: "/zone/user", query: { id } });
    },
    imgCall(val) {
      if (this.editIndex0 !== -1){
        for (let i in val) {
          this.form.payList[this.editIndex0].img = val[i].url.replace("/xydj-admin", "");
        }
      }
    },
  },
};

</script>
<style scoped>
.form-layer {
  width: 100%;
}

#map {
  margin-top: 30px;
  width: 100%;
  height: 300px;
  border: 1px solid gray;
  box-sizing: border-box;
  overflow: hidden;
}

.el-dialog {
  min-width: 550px;
}

.el-dialog__body {
  padding: 10px;
}

.el-form-item--mini.el-form-item {
  margin-left: 120px;
}
</style>
