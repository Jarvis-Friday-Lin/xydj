<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="联系人" prop="client">
        <el-input v-model="queryParams.client" placeholder="请输入委托人" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="电话" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入电话" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="状态" prop="phone">
        <el-select v-model="queryParams.state">
          <el-option
            v-for="dict in dict.type.recycle_order_state"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['admin:recycleOrder:add']">新增</el-button>
      </el-col>
<!--      <el-col :span="1.5">
        <el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate"
          v-hasPermi="['admin:recycleOrder:edit']">修改</el-button>
      </el-col>-->
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete"
          v-hasPermi="['admin:recycleOrder:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
<!--        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"-->
<!--          v-hasPermi="['admin:recycleOrder:export']">导出</el-button>-->
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading && initLoad" :data="recycleOrderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="小区" align="center" prop="communityId" :formatter="communityFormatter"/>
      <el-table-column label="楼栋号" align="center" prop="roomNum" />
      <el-table-column label="联系人" align="center" prop="linkName" />
      <el-table-column label="电话" align="center" prop="phone" />
      <el-table-column label="预约时间" align="center" prop="reserveTime" width="150"/>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="订单状态" align="center" prop="state">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.recycle_order_state" :value="scope.row.state"/>
        </template>
      </el-table-column>
      <el-table-column label="回收处理人" align="center" prop="userName" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width"  width="150">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['admin:recycleOrder:edit']" v-if="scope.row.state === 0">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleRecycle(scope.row)"
            v-hasPermi="['admin:recycleOrder:recycle']" v-if="scope.row.state === 0 || scope.row.state === 1">回收</el-button>
          <el-button size="mini" type="text" icon="el-icon-check" @click="handleOver(scope.row)"
                     v-hasPermi="['admin:recycleOrder:over']" v-if="scope.row.state === 1">完成</el-button>
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改回收下单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-tabs v-model="activeTabName">
          <el-tab-pane label="基本信息" name="base">
            <el-form-item label="小区" prop="communityId">
              <el-select v-model="form.communityId" filterable style="width: 100%" :disabled="readOnly !== 0">
                <el-option v-for="item in communityList" :key="item.communityId" :label="item.communityName"
                           :value="item.communityId">
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="楼栋号" prop="roomNum">
              <el-input v-model="form.roomNum" placeholder="请输入房间号" :disabled="readOnly !== 0"/>
            </el-form-item>
            <el-form-item label="联系人" prop="linkName">
              <el-input v-model="form.linkName" placeholder="请输入联系人" :disabled="readOnly !== 0"/>
            </el-form-item>
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" :disabled="readOnly !== 0"/>
            </el-form-item>
            <el-form-item label="收款二维码" prop="payInfo">
              <image-upload :value="form.payInfo" @input="imgCall2" :limit="1" :fileSize="5" v-if="readOnly === 0"></image-upload>
              <image-preview :src="`${baseUrl}${form.payInfo}`" :width="150" :height="150" v-else/>
            </el-form-item>
            <el-form-item label="预约时间" prop="reserveTime">
              <el-date-picker
                :disabled="readOnly !== 0"
                v-model="form.reserveTime"
                type="datetime"
                placeholder="选择预约时间"
                default-time="12:00:00"
                value-format="yyyy-MM-dd HH:mm:ss"
                style="width: 100%">
              </el-date-picker>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input type="textarea" :rows="2" v-model="form.remark" placeholder="请输入备注" :disabled="readOnly !== 0"/>
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="详细信息" name="info">
            <el-table :data="form.info" style="width: 100%">
              <el-table-column label="回收类别" align="center" prop="name">
                <template slot-scope="scope">
                  <el-select v-model="scope.row.sortId" filterable style="width: 100%" v-if="scope.$index === editIndex" @change="selectChange">
                    <el-option v-for="item in recycleSortList" :key="item.id" :label="`${item.classifyName}(${item.price}元/kg)`"
                               :value="item.id">
                    </el-option>
                  </el-select>
                  <span v-else>{{ scope.row.name }}</span>
                </template>
              </el-table-column>
<!--              <el-table-column label="预计重量" align="center" prop="width" width="80">
                <template slot-scope="scope">
                  <el-input v-model="scope.row.width" placeholder="请输入重量" v-if="scope.$index === editIndex && readOnly === 0"/>
                  <span v-else>{{ scope.row.width }}kg</span>
                </template>
              </el-table-column>-->
              <el-table-column label="实际重量" align="center" prop="realWidth">
                <template slot-scope="scope">
                  <el-input-number v-model="scope.row.realWidth" controls-position="right" :min="0" :precision="2" :max="99999"
                            v-if="scope.$index === editIndex" @change="countPrice"/>
                  <span v-else>{{ scope.row.realWidth }}kg</span>
                </template>
              </el-table-column>
              <el-table-column label="称重图片" align="center" prop="img">
                <template slot-scope="scope">
                  <image-upload :value="scope.row.img" @input="imgCall3" :limit="1" :fileSize="20" v-if="scope.$index === editIndex" :is-show-tip="false"/>
                  <image-preview :src="`${baseUrl}${scope.row.img}`" :width="50" :height="50" v-else/>
                </template>
              </el-table-column>
              <el-table-column align="right" width="100" v-if="readOnly !== 2">
                <template slot="header" slot-scope="scope">
                  <el-button size="mini" type="primary" @click="handleAddInfo">添 加</el-button>
                </template>
                <template slot-scope="scope">
                  <el-button
                    size="mini"
                    v-if="scope.$index === editIndex"
                    @click="editIndex = -1">确定</el-button>
                  <el-button
                    size="mini"
                    v-else
                    @click="editIndex= scope.$index">编辑</el-button>
                  <el-button
                    size="mini"
                    type="danger"
                    @click="handleDelInfo(scope.$index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-form-item label="总计价格" prop="realPrice">
              {{form.price}} 元
            </el-form-item>
<!--            <el-form-item label="实际付款" prop="realPrice">-->
<!--              <el-input-number v-model="form.realPrice" controls-position="right" :min="0" :precision="2" :max="99999" :disabled="readOnly === 2"></el-input-number>-->
<!--            </el-form-item>-->
            <el-form-item label="付款证明" prop="overProve">
              <image-upload :value="form.overProve" @input="imgCall1" :limit="1" :fileSize="20" v-if="readOnly !== 2"/>
              <image-preview :src="`${baseUrl}${form.overProve}`" :width="150" :height="150" v-else/>
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm" v-if="readOnly !== 2">确 定</el-button>
        <el-button @click="cancel">{{ readOnly === 2 ? '返 回' : '取 消' }}</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    listRecycleOrder,
    getRecycleOrder,
    delRecycleOrder,
    addRecycleOrder,
    updateRecycleOrder
  } from "@/api/admin/recycleOrder";
  import ImageUpload from "@/components/ImageUpload"
  import { listCommunity } from '@/api/admin/community'
  import { listRecycleSort } from '@/api/admin/recycleSort'
  export default {
    name: "RecycleOrder",
    dicts: ['recycle_order_state'],
    components:{
      ImageUpload,
    },
    data() {
      return {
        baseUrl: process.env.VUE_APP_BASE_API,
        visible: false,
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
        // 回收下单表格数据
        recycleOrderList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          linkName: undefined,
          phone: undefined,
          state: undefined
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          reserveTime: [{
            required: true,
            message: "预约时间不能为空",
            trigger: "blur"
          }],
          communityId: [{
            required: true,
            message: "小区不能为空",
            trigger: "blur"
          }],
          linkName: [{
            required: true,
            message: "联系人不能为空",
            trigger: "blur"
          }],
          phone: [{
            required: true,
            message: "联系电话不能为空",
            trigger: "blur"
          }],
          roomNum: [{
            required: true,
            message: "房间号不能为空",
            trigger: "blur"
          }]
        },
        activeTabName: 'base',
        communityList: [],
        recycleSortList: [],
        editIndex: -1,
        initLoad: false,
        readOnly: 0
      };
    },
    created() {
      this.init();
      this.getList();

    },
    methods: {
      async init(){
        this.initLoad = true
        await listCommunity({ pageNum: 1, pageSize: 100}).then(response => {
          this.communityList = response.rows;
        });
        await listRecycleSort({ pageNum: 1, pageSize: 100}).then(response => {
          this.recycleSortList = response.rows;
          this.initLoad = false
        });
      },
      /** 查询回收下单列表 */
      getList() {
        this.loading = true;
        listRecycleOrder(this.queryParams).then(response => {
          this.recycleOrderList = response.rows;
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
          communityId: undefined,
          linkName: undefined,
          phone: undefined,
          payInfo: undefined,
          reserveTime: undefined,
          price: 0,
          remark: undefined,
          info: [],
          realPrice: 0,
          overProve: undefined,
          roomNum: undefined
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
        console.log('重置')
        this.resetForm("queryForm");
        this.queryParams.state = null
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
        this.title = "添加回收下单";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.loading = true;
        this.reset();
        const id = row.id || this.ids
        getRecycleOrder(id).then(response => {
          this.loading = false;
          this.form = response.data;
          this.open = true;
          this.title = "修改回收下单";
          this.readOnly = 0
        });
      },
      /** 提交按钮 */
      submitForm() {
        console.log("form>>>>",this.form)
        this.$refs["form"].validate(valid => {
          if (valid) {
            this.buttonLoading = true;
            if (this.form.id != null) {
              const data = {
                ...this.form
              }
              if (this.readOnly === 1){
                data.state = 1
              }
              updateRecycleOrder(data).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              }).finally(() => {
                this.buttonLoading = false;
              });
            } else {
              addRecycleOrder(this.form).then(response => {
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
        this.$modal.confirm('是否确认删除回收下单编号为"' + ids + '"的数据项？').then(() => {
          this.loading = true;
          return delRecycleOrder(ids);
        }).then(() => {
          this.loading = false;
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {}).finally(() => {
          this.loading = false;
        });
      },
      /** 导出按钮操作 */
      handleExport() {
        this.download('admin/recycleOrder/export', {
          ...this.queryParams
        }, `recycleOrder_${new Date().getTime()}.xlsx`)
      },
      imgCall1(val){
        for (let i in val) {
          this.form.overProve = val[i].url.replace("/xydj-admin", "");
        }
      },
      imgCall2(val){
        for (let i in val) {
          this.form.payInfo = val[i].url.replace("/xydj-admin", "");
        }
      },
      imgCall3(val){
        if (this.editIndex !== -1){
          for (let i in val) {
            this.form.info[this.editIndex].img = val[i].url.replace("/xydj-admin", "");
          }
        }
      },
      handleAddInfo(){
        this.form.info.push({sortId: undefined, width: '0', realWidth: 0, img: ''})
        this.editIndex = this.form.info.length -1
      },
      handleDelInfo(index){
       this.form.info.splice(index,1)
      },
      selectChange(val){
        console.log('val>>>',val)
        const res = this.recycleSortList.find(item => item.id === val)
        if (res && this.editIndex !== -1){
          this.form.info[this.editIndex].name = `${res.classifyName}(${res.price}元/kg)`
        }
      },
      communityFormatter(row, column){
        return this.communityList.find(item => item.communityId === row.communityId).communityName
      },
      handleRecycle(row) {
        this.loading = true;
        this.reset();
        const id = row.id
        getRecycleOrder(id).then(response => {
          this.loading = false;
          this.form = response.data;
          console.log('from>>>>',this.form)
          this.open = true;
          this.title = "回收处理";
          this.readOnly = 1
        });
      },
      handleView(row){
        this.loading = true;
        this.reset();
        const id = row.id
        getRecycleOrder(id).then(response => {
          this.loading = false;
          this.form = response.data;
          this.open = true;
          this.title = "回收详细";
          this.readOnly = 2
        });
      },
      handleOver(row){
        const data = {
          id: row.id,
          state: 2
        }
        updateRecycleOrder(data).then(response => {
          this.$modal.msgSuccess("操作成功");
          this.open = false;
          this.getList();
        }).finally(() => {
          this.buttonLoading = false;
        });
      },
      countPrice(val){
        console.log('value>>>',val)
        let sum = 0.00
        if(this.form.info && this.form.info.length > 0){
          this.form.info.forEach(item => {
            let str = item.name.substr(item.name.indexOf("(")+1)
            str = str.substring(0,str.indexOf("元"))
            const price = parseFloat(str) || 0
            sum += price*item.realWidth
          })
        }
        this.form.price = sum
        console.log('sum>>>',sum)
      }
    }
  };

</script>
