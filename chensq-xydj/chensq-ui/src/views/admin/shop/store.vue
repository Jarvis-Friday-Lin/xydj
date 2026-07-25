<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="分类" prop="categoryId">
        <el-select v-model="queryParams.categoryId" placeholder="请选择" clearable>
          <el-option v-for="(item, index) in categoryList" :key="index" :label="item.valueStr" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="商户名称" prop="storeName">
        <el-input v-model="queryParams.storeName" placeholder="请输入商户名称" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="创建时间" prop="craeteTime">
        <el-date-picker clearable v-model="queryParams.craeteTime" type="date" value-format="yyyy-MM-dd"
          placeholder="请选择创建时间">
        </el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:store:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:store:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:store:remove']">删除</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="storeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="商店类别" align="center" prop="categoryId" :formatter="categoryFormatter" />
      <el-table-column label="商店名称" align="center" prop="storeName" />
      <el-table-column label="管理部门" align="center" prop="dept.deptName" />
      <!-- <el-table-column label="商户照片" align="center" prop="storeImg" /> -->
      <el-table-column label="商店logo" width="80">
        <template slot-scope="scope">
          <image-preview :src="`${baseUrl}${scope.row.storeImg}`" :width="50" :height="50" />
        </template>
      </el-table-column>
      <el-table-column label="商户电话" align="center" prop="phone" />
      <el-table-column label="详细地址" align="center" prop="address" />
      <el-table-column label="所属小区" align="center" prop="communityId" :formatter="communityFormatter" />
      <!-- 页面新增管理字段 开始-->
      <el-table-column label="管理" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-s-shop" @click="toGoodsManage(scope.row)"
            v-hasPermi="['admin:goods:list']">商品管理</el-button>
          <el-button size="mini" type="text" icon="el-icon-s-operation" @click="toCategoryManage(scope.row)"
            v-hasPermi="['admin:TycCategory:list']">分类管理</el-button>
          <el-button size="mini" type="text" icon="el-icon-postcard" @click="handleAddSettlement(scope.row)"
            v-hasPermi="['admin:TycCategory:list']">结算申请</el-button>
          <el-button size="mini" type="text" icon="el-icon-postcard" @click="handlePrint(scope.row)"
                     v-hasPermi="['admin:TycCategory:list']">打印管理</el-button>
        </template>
      </el-table-column>
      <!-- 页面新增管理字段 结束-->

      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:store:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['admin:store:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改商户对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" filterable>
            <el-option v-for="item in categoryList" :key="item.id" :label="item.valueStr" :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="管理部门" prop="deptId">
          <treeselect v-model="form.deptId" :options="deptOptions" :show-count="true" placeholder="请选择管理部门" />
        </el-form-item>
        <el-form-item label="商户名称" prop="storeName">
          <el-input v-model="form.storeName" placeholder="请输入商户名称" />
        </el-form-item>
        <el-form-item label="商户照片" prop="storeImg">
          <image-upload :value="form.storeImg" @input="imgCall" :limit="1" :fileSize="20"></image-upload>
        </el-form-item>

        <el-form-item label="商户电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入商户电话" />
        </el-form-item>

        <el-form-item label="详细地址" prop="address">
          <!-- <el-input v-model="form.address" placeholder="请输入详细地址" /> -->
          <el-button @click="showMap">{{ form.address || '选择地址' }}</el-button>
          <baidu-map ref="bmapAddressSelect" :mapId="mapId" @confirmMapAddress="confirmMapAddress" :lat="defLat"
            :lng="defLng"></baidu-map>
        </el-form-item>
        <el-form-item label="地址名称" prop="addressName">
          <el-input v-model="form.addressName" placeholder="请输入地址名称" />
        </el-form-item>
        <el-form-item label="商户描述" prop="storeDescription">
          <el-input v-model="form.storeDescription" placeholder="请输入商户概述" />
        </el-form-item>
<!--        <el-form-item label="小区" prop="communityId">-->
<!--          <el-select v-model="form.communityId" filterable>-->
<!--            <el-option v-for="item in communityList" :key="item.communityId" :label="item.communityName"-->
<!--              :value="item.communityId">-->
<!--            </el-option>-->
<!--          </el-select>-->
<!--        </el-form-item>-->
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="其他文件" prop="file">
          <!-- <el-input v-model="form.address" placeholder="请输入详细地址" /> -->
          <file-upload :value="form.file" @input="fileCall" :limit="5" :fileSize="20" :fileType="ft"></file-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog title="结算申请" :visible.sync="openSettlement" width="740px" append-to-body>
      <el-form ref="form" :model="formSlt" label-width="80px">
        <!-- <el-form-item label="商户id" prop="storeId">
          <el-input v-model="form.storeId" placeholder="请输入商户id" />
        </el-form-item> -->
        <el-form-item>
          <el-transfer v-model="orderList" :props="{
            key: 'id',
            label: 'id'
          }" :data="dataList" :titles="['可结算订单', '申请结算订单']">
          </el-transfer>
        </el-form-item>
        <el-form-item label="结算金额" prop="amount">
          <el-popover trigger="hover" placement="top">
            <P>总分成比例：{{ divideSum }}</P>
            <P v-for="item, index in divideList" :key="index">{{ item.name }}: {{ item.value }}</P>
            <div slot="reference" class="name-wrapper">
              ￥{{ formSlt.amount }}
            </div>
          </el-popover>
        </el-form-item>
        <el-tabs v-model="formSlt.settlementType">
          <el-tab-pane label="银行卡" name="bank">
            <el-form-item label="结算银行">
              <el-input v-model="formSlt.settlementBank" placeholder="请输入结算银行" />
            </el-form-item>
            <el-form-item label="结算银行卡号">
              <el-input v-model="formSlt.settlementBankCard" placeholder="请输入结算银行卡号" />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="支付宝" name="aliPay">
            <el-form-item label="支付宝账号">
              <el-input v-model="formSlt.alipayAccount" placeholder="请输入支付宝账号" />
            </el-form-item>
            <!-- <el-form-item label="收款二维码">
              <image-upload :value="formSlt.paymentCode" @input="qrcodeUp" :limit="1" :fileSize="20"></image-upload>
            </el-form-item> -->
          </el-tab-pane>
          <el-tab-pane label="微信" name="wechatPay">
            <el-form-item label="微信号">
              <el-input v-model="formSlt.wechatNo" placeholder="请输入微信号" />
            </el-form-item>
            <!-- <el-form-item label="收款二维码">
              <image-upload :value="formSlt.paymentCode" @input="qrcodeUp" :limit="1" :fileSize="20"></image-upload>
            </el-form-item> -->
          </el-tab-pane>
        </el-tabs>
        <el-form-item label="商户备注">
          <el-input v-model="formSlt.mark" placeholder="请输入商户备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitFormSlt">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="打印管理" :visible.sync="openPrintTable" width="740px" append-to-body>
      <el-table :data="printData" style="width: 100%">
        <el-table-column label="打印机编号" align="center" prop="snNum">
          <template slot-scope="scope">
            <el-input v-model="scope.row.snNum" placeholder="请输入打印机编号" v-if="scope.$index === editIndex"/>
            <span v-else>{{ scope.row.snNum }}</span>
          </template>
        </el-table-column>
        <el-table-column label="密钥" align="center" prop="key">
          <template slot-scope="scope">
            <el-input v-model="scope.row.key" placeholder="请输入打印机密钥" v-if="scope.$index === editIndex"/>
            <span v-else>******</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
            ></el-switch>
          </template>
        </el-table-column>
        <el-table-column align="right" width="250">
          <template slot="header" slot-scope="scope">
            <el-button size="mini" type="primary" @click="handleAddPrint">添 加</el-button>
          </template>
          <template slot-scope="scope">
            <el-button
              size="mini"
              v-if="scope.$index === editIndex"
              @click="editIndex = -1">确定</el-button>
            <el-button
              size="mini"
              v-else
              @click="handleEditPrint(scope.$index)">编辑</el-button>
            <el-button
              size="mini"
              type="danger"
              @click="handleDelPrint(scope.$index)">删除</el-button>
            <el-button
              size="mini"
              @click="handleTestPrint(scope.row)">测试</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitPrint">保 存</el-button>
        <el-button type="danger" @click="openPrintTable = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  listStore,
  getStore,
  delStore,
  addStore,
  updateStore,
  getDivideByStoreId, updatePrintData, testPrint
} from '@/api/admin/store'
import { deptTreeSelect } from "@/api/system/user"
import {
  listTycCategory
} from "@/api/admin/tycCategory";
import {
  listCommunity,
} from "@/api/admin/community";
import BaiduMap from "@/components/BaiduMap";
import FileUpload from "@/components/FileUpload"
import ImageUpload from "@/components/ImageUpload"
import Treeselect from "@riophae/vue-treeselect";
import { listOrder, listOrderOver } from '@/api/admin/order'
import { addStoreSettlement } from "@/api/admin/storeSettlement";
import "@riophae/vue-treeselect/dist/vue-treeselect.css";
export default {
  name: "Store",
  components: {
    BaiduMap,
    FileUpload,
    ImageUpload,
    Treeselect
  },
  data() {
    return {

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
      // 商户表格数据
      storeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      openSettlement: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        categoryId: undefined,
        storeName: undefined,
        phone: undefined,
        craeteTime: undefined,
      },
      // 表单参数
      form: {},
      formSlt: {},
      // 表单校验
      rules: {

        categoryId: [{
          required: true,
          message: "请选择分类",
          trigger: "blur"
        }],
        storeName: [{
          required: true,
          message: "商户名称不能为空",
          trigger: "blur"
        }],
        phone: [{
          required: true,
          message: "商户电话不能为空",
          trigger: "blur"
        }],
      },
      //分类列表
      categoryList: [],
      //小区列表
      communityList: [],
      //地图选点中心
      defLat: undefined,
      defLng: undefined,
      baseUrl: process.env.VUE_APP_BASE_API,
      ft: ["jpg", "jpeg", "png", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "pdf", "zip", "rar"],
      mapId: "store-map",
      // 部门树选项
      deptOptions: undefined,
      orderList: [],
      dataList: [],
      divideList: [],
      divideSum: 0.0,

      openPrintTable: false,
      printData: [],
      editIndex: -1,
      printDataId: null
    };
  },
  watch: {
    orderList: function (newVal, oldVal) {
      console.log("新", newVal);
      this.formSlt.amount = 0;
      this.orderList.map(item => {
        this.dataList.map(item2 => {
          if (item == item2.id) {
            this.formSlt.amount = this.formSlt.amount + item2.realPayAmount * (1 - this.divideSum / 100) / 100;
          }
        })
      })
    }
  },
  created() {
    console.log("router", this.$route.query.categoryId);
    if (this.$route.query.categoryId) {
      this.queryParams.categoryId = parseInt(this.$route.query.categoryId);
    }
    this.getList();
    this.getCategoryList();
    this.getDeptTree();
    this.getCommunityList();
  },
  methods: {
    /** 查询商户列表 */
    getList() {
      this.loading = true;
      listStore(this.queryParams).then(response => {
        this.storeList = response.rows;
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
        id: undefined,
        categoryId: undefined,
        communityId: undefined,
        storeName: undefined,
        storeImg: undefined,
        storeDescription: undefined,
        phone: undefined,
        remark: undefined,
        address: undefined,
        addressName: undefined,
        latitude: undefined,
        lonitude: undefined,
        craeteTime: undefined,
        updateTime: undefined,
        createBy: undefined,
        updateBy: undefined,
        file: undefined,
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加商户";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getStore(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改商户";
      });
    },
    handlePrint(row){
      this.printData = []
      this.printDataId = null
      if (row.id){
        console.log('打印设置》》》',row)
        this.openPrintTable = true
        this.printDataId = row.id
        getStore(row.id).then(res => {
          if (res.data.printData){
            this.printData = res.data.printData
          }
        })
      }
    },
    handleAddPrint(){
      this.printData.push({
        snNum: '',
        key: '',
        status: 1
      })
      this.editIndex = this.printData.length - 1
    },
    handleEditPrint(index){
      console.log('编辑')
      this.editIndex = index
    },
    handleDelPrint(index){
      this.printData.splice(index,1)
      console.log('删除>>>>',this.printData)
    },
    handleTestPrint(row){
      testPrint(row).then(res => {
        this.$modal.msgSuccess(res.data.message);
      })
    },
    submitPrint(){
      if (!this.printData || this.printData.length < 1) {
        this.$modal.msgError("没有数据需要保存");
        return
      }
      const data = {
        id: this.printDataId,
        printData: this.printData
      }
      console.log('data>>>',data)
      if (data.id){
        updatePrintData(data).then(response => {
          this.$modal.msgSuccess("修改成功");
        }).finally(() => {
          this.openPrintTable = false;
        });
      }
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.id != null) {
            updateStore(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addStore(this.form).then(response => {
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
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除商户编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delStore(ids);
      }).then(() => {
        this.loading = false;
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { }).finally(() => {
        this.loading = false;
      });
    },
    //分类列格式化方法
    categoryFormatter(row) {
      for (let i = 0; i < this.categoryList.length; i++) {
        if (this.categoryList[i].id == row.categoryId) {
          return this.categoryList[i].valueStr;
        }
      }
    },
    //查询分类列表
    getCategoryList() {
      listTycCategory({ keyStr: "store" }).then(response => {
        this.categoryList = response.rows;
      })
    },
    //查询小区列表
    getCommunityList() {
      listCommunity().then(res => {
        this.communityList = res.rows;
      })
    },
    communityFormatter(row) {
      for (let i = 0; i < this.communityList.length; i++) {
        if (this.communityList[i].communityId == row.communityId) {
          return this.communityList[i].communityName;
        }
      }
    },
    //跳转商品管理页面
    toGoodsManage(row) {
      const id = row.id
      this.$router.push({ path: "/shop/goods", query: { id } });
    },
    //跳转商品分类管理
    toCategoryManage(row) {
      console.log(row);
      const id = row.id
      this.$router.push({ path: "/shop/tycCategory", query: { categoryType: 2, id } });
    },
    showMap() {
      let lat = parseFloat(this.form.latitude);
      let lng = parseFloat(this.form.lonitude);
      if (!lat) {
        lat = undefined;
      }
      if (!lng) {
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
        this.form.address = city + district + address;
      } else {
        this.form.address = province + city + district + address;

      }
      this.form.addressName = addressName;
      this.form.latitude = latitude;
      this.form.lonitude = longitude;
    },
    //文件上传回调
    imgCall(val) {
      for (let i in val) {
        this.form.storeImg = val[i].url.replace("/xydj-admin", "");
      }
    },
    fileCall(val) {
      let fielList = [];
      for (let i in val) {
        let obj = {};
        obj.url = val[i].url.replace("/xydj-admin", "");
        obj.name = val[i].name;
        fielList.push(obj);
      }
      this.form.file = fielList;
    },
    getDeptTree() {
      deptTreeSelect().then(response => {
        this.deptOptions = response.data;
      });
    },
    async handleAddSettlement(row) {
      this.formSlt = {};
      this.formSlt.storeId = row.id;
      this.formSlt.settlementType = 'bank';
      const res2 = await getDivideByStoreId(row.id)
      console.log("res2", res2)
      this.divideList = [];
      this.divideSum = 0;
      res2.rows.map(item => {
        this.divideSum += parseFloat(item.percentage);
        this.divideList = this.divideList.concat(item.percentageList);
      })
      let params = {
        pageNum: 1,
        pageSize: 1000,
        orderByColumn: 'createTime',
        isAsc: 'desc',
        orderStatus: '2',
        storeId: row.id
      };
      const res = await listOrderOver(params);
      this.orderList = [];
      this.dataList = res.rows;
      // res.rows.map(item => {
      //   this.orderList.push({ label: '订单号：' + item.id, key: item.id })
      // })
      console.log("dataList", this.dataList)
      this.openSettlement = true;
    },
    submitFormSlt() {
      if (this.verifyFormSlt()) {
        this.formSlt.orderIds = this.orderList.join(",");
        addStoreSettlement(this.formSlt).then(() => {
          this.$modal.msgSuccess("申请成功");
          this.openSettlement = false;
        }).catch(() => { }).finally(() => {
          this.loading = false;
        });
      }
    },
    verifyFormSlt() {
      if (!this.formSlt.storeId || this.formSlt.storeId.length <= 0) {
        return false
      }
      if (this.dataList.length <= 0) {
        this.$modal.msgError("请选择结算订单");
        return false
      }
      return true;
    },
    qrcodeUp() {
      for (let i in val) {
        this.formSlt.paymentCode = val[i].url.replace("/xydj-admin", "");
      }
    }
  }
};

</script>
