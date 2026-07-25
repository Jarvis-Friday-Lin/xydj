<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="订单类型" prop="orderType">
        <el-select v-model="queryParams.orderType" placeholder="请选择" clearable>
          <el-option v-for="dict in dict.type.tyc_order_type" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="订单状态" prop="orderStatus">
        <el-select v-model="queryParams.orderStatus" placeholder="请选择" clearable>
          <el-option v-for="item, index in orderStatusList" :key="index" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="商店" prop="storeId">
        <el-select v-model="queryParams.storeId" placeholder="请选择" clearable>
          <el-option v-for="item in storeList" :key="item.id" :label="item.storeName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="下单时间">
        <el-date-picker v-model="daterangeCreateTime" style="width: 240px" value-format="yyyy-MM-dd HH:mm:ss"
          type="daterange" range-separator="-" :unlink-panels="true" start-placeholder="开始日期" end-placeholder="结束日期"
          :default-time="['00:00:00', '23:59:59']"></el-date-picker>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['admin:order:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单号" align="center" prop="id" />
      <el-table-column label="商店" align="center" prop="storeId">
        <template slot-scope="scope" v-if="scope.row.store">
          {{ scope.row.store.storeName || "" }}
        </template>
      </el-table-column>
      <el-table-column label="用户id" align="center" prop="userId" />
      <el-table-column label="订单类型" align="center" prop="orderType">
        <template slot-scope="scope">
          <el-tag :type="getorderTypeTagType(scope.row.orderType)" effect="plain" size="mini">
            {{ getorderTypeTagLabel(scope.row.orderType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="支付方式" align="center" prop="payType">
        <template slot-scope="scope">
          <el-popover trigger="hover" placement="top">
            <p>交易号: {{ scope.row.transactionId || '未付款' }}</p>
            <p>实付金额: {{ scope.row.realPayAmount / 100 }}</p>
            <div slot="reference" class="name-wrapper">
              <el-tag :type="getPayTypeTagType(scope.row.payType)" effect="plain" size="mini">
                {{ getPayTypeTagLabel(scope.row.payType) }}
              </el-tag>
            </div>
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column label="商品总价" align="center" prop="totalAmount" :formatter="totalAmountFor" />
      <el-table-column label="订单状态" align="center" prop="orderStatus">
        <template slot-scope="scope">
          <el-tag :type="getorderStatusTagType(scope.row.orderStatus)" effect="plain" size="mini">
            {{ getorderStatusTagLabel(scope.row.orderStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)">订单详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改订单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-descriptions class="margin-top" :column="2" size="medium">
        <el-descriptions-item label="订单id">{{ form.id }}</el-descriptions-item>
        <el-descriptions-item label="用户id">{{ form.userId }}</el-descriptions-item>
        <el-descriptions-item label="商店" v-if="form.store">{{ form.store.storeName }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">
          <el-tag :type="getorderTypeTagType(form.orderType)" effect="plain" size="mini">
            {{ getorderTypeTagLabel(form.orderType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getorderStatusTagType(form.orderStatus)" effect="plain" size="mini">
            {{ getorderStatusTagLabel(form.orderStatus) }}
          </el-tag>
        </el-descriptions-item>

        <el-descriptions-item label="商品总价">{{ form.totalAmount / 100 }}</el-descriptions-item>
        <el-descriptions-item label="商品总数">{{ form.totalGoods }}</el-descriptions-item>
        <el-descriptions-item label="实际付款" v-if="form.payType">{{ form.realPayAmount }}</el-descriptions-item>
        <el-descriptions-item label="付款方式" v-if="form.payType">
          <el-tag :type="getPayTypeTagType(form.payType)" effect="plain" size="mini">
            {{ getPayTypeTagLabel(form.payType) }}
          </el-tag>
        </el-descriptions-item>

        <el-descriptions-item label="用户备注">{{ form.remark }}</el-descriptions-item>
        <el-descriptions-item label="下单时间" v-if="form.createTime">{{ form.createTime }}</el-descriptions-item>
        <el-descriptions-item label="预约时间" v-if="form.reservationTime">{{ form.reservationTime }}</el-descriptions-item>
        <el-descriptions-item label="完成时间" v-if="form.completeTime">{{ form.completeTime }}</el-descriptions-item>
        <el-descriptions-item label="付款时间" v-if="form.payTime">{{ form.payTime }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer" class="dialog-footer">
        <!-- <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button> -->
        <el-button @click="cancel">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listOrder, getOrder, delOrder, addOrder, updateOrder } from "@/api/admin/order";
import {
  list2Store,
} from "@/api/admin/store";
export default {
  name: "Order",
  dicts: ['tyc_order_type'],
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
      // 订单表格数据
      orderList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败时间范围
      daterangeReservationTime: [],
      // 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败时间范围
      daterangeCreateTime: [],
      // 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败时间范围
      daterangePayTime: [],
      // 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败时间范围
      daterangeCompleteTime: [],
      // 0:待支付 1:进行中 2:已完成 3:取消 4:待取消 5:取消失败时间范围
      daterangeCancelTime: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        orderByColumn: "createTime",
        isAsc: "desc",
        storeId: undefined,
        userId: undefined,
        orderType: undefined,
        payType: undefined,
        orderStatus: undefined,
        reservationTime: undefined,
        createTime: undefined,
        payTime: undefined,
        completeTime: undefined,
        cancelTime: undefined,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
      },
      storeList: [],
      orderStatusList: [
        { label: '待支付', value: '0' },
        { label: '已支付', value: '1' },
        { label: '已完成', value: '2' },
        { label: '已取消', value: '3' },
        { label: '已退款', value: '7' },
        { label: '退款异常', value: '6' }]
    };
  },
  created() {
    this.getStoreList()
    this.getList();
  },
  methods: {
    getStoreList(){
      this.storeList = []
      list2Store().then(res => {
        this.storeList = res
      })
    },
    /** 查询订单列表 */
    getList() {
      this.loading = true;
      this.queryParams.params = {};

      if (null != this.daterangeCreateTime && '' != this.daterangeCreateTime) {
        this.queryParams.params["beginCreateTime"] = this.daterangeCreateTime[0];
        this.queryParams.params["endCreateTime"] = this.daterangeCreateTime[1];
      }
      listOrder(this.queryParams).then(response => {
        this.orderList = response.rows;
        console.log("res", response);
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
        storeId: undefined,
        store: undefined,
        userId: undefined,
        linkName: undefined,
        linkPhone: undefined,
        linkAddress: undefined,
        linkZoneName: undefined,
        remark: undefined,
        orderType: undefined,
        payType: undefined,
        totalAmount: undefined,
        totalGoods: undefined,
        realPayAmount: undefined,
        transactionId: undefined,
        isComment: undefined,
        reservationTime: undefined,
        createTime: undefined,
        payTime: undefined,
        completeTime: undefined,
        cancelTime: undefined,
        orderStatus: undefined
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
      this.daterangeReservationTime = [];
      this.daterangeCreateTime = [];
      this.daterangePayTime = [];
      this.daterangeCompleteTime = [];
      this.daterangeCancelTime = [];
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
      this.title = "添加订单";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getOrder(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改订单";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.id != null) {
            updateOrder(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addOrder(this.form).then(response => {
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
      this.$modal.confirm('是否确认删除订单编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delOrder(ids);
      }).then(() => {
        this.loading = false;
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {
      }).finally(() => {
        this.loading = false;
      });
    },
    /** 导出按钮操作 */
    handleExport() {
      const date = new Date()
      this.download('admin/order/export', {
        ...this.queryParams
      }, `订单报表${new Date().toLocaleDateString()}.xlsx`)
    },
    /**查看详情按钮 */
    handleView(row) {
      this.$store.dispatch('csq/setOdShow', true)
      this.$store.dispatch('csq/setOdData', row)
      this.$store.dispatch('csq/setOdTitle', "订单详情")
      this.$store.dispatch('csq/setCallback', () => {
        this.getList();
      })
      // this.reset();
      // this.form = row
      // this.open = true;
      // this.title = "订单详情";
    },
    totalAmountFor(row) {
      return `￥${row.totalAmount / 100}`
    },
    getPayTypeTagType(payType) {
      if (payType === '1') {
        return 'success';
      } else if (payType === '2') {
        return '';
      } else if (payType) {
        return 'info';
      } else {
        return 'danger';
      }
    },
    getPayTypeTagLabel(payType) {
      if (payType === '1') {
        return '微信';
      } else if (payType === '2') {
        return '支付宝';
      } else if (payType) {
        return '其他方式';
      } else {
        return '未支付';
      }
    },
    getorderStatusTagLabel(status) {
      if (status === '0') {
        return '待支付';
      } else if (status === '1') {
        return '已支付';
      } else if (status === '2') {
        return '已完成';
      } else if (status === '3') {
        return '已取消';
      } else if (status === '4') {
        return '退款申请';
      } else if (status === '5') {
        return '退款失败';
      } else if (status === '6') {
        return '退款异常';
      } else if (status === '7') {
        return '已退款';
      } else {
        return '未知';
      }
    },
    getorderStatusTagType(status) {
      if (status === '1') {
        return '';
      } else if (status === '2') {
        return 'success';
      } else if (status === '3') {
        return 'danger';
      } else {
        return 'info';
      }
    },
    getorderTypeTagType(orderType) {
      if (orderType === '0') {
        return '';
      } else if (orderType === '1') {
        return 'info';
      } else if (orderType === '2') {
        return 'success';
      } else if (orderType) {
        return 'danger';
      }
    },
    getorderTypeTagLabel(orderType) {
      if (orderType === '0') {
        return '配送';
      } else if (orderType === '1') {
        return '到店';
      } else if (orderType === '2') {
        return '点餐';
      } else if (orderType) {
        return '未知';
      }
    },
  }
};
</script>
