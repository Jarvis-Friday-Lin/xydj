<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <!-- <el-form-item label="商户id" prop="storeId">
        <el-input
          v-model="queryParams.storeId"
          placeholder="请输入商户id"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->
      <!-- <el-form-item label="结算单号" prop="orderIds">
        <el-input
          v-model="queryParams.orderIds"
          placeholder="请输入结算单号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->

      <el-form-item label="结算姓名" prop="settlementName">
        <el-input v-model="queryParams.settlementName" placeholder="请输入结算姓名" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <!-- <el-form-item label="结算银行" prop="settlementBank">
        <el-input
          v-model="queryParams.settlementBank"
          placeholder="请输入结算银行"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->
      <!-- <el-form-item label="结算银行卡号" prop="settlementBankCard">
        <el-input
          v-model="queryParams.settlementBankCard"
          placeholder="请输入结算银行卡号"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item> -->
      <el-form-item label="结算时间" prop="settlementTime">
        <el-date-picker clearable v-model="queryParams.settlementTime" type="date" value-format="yyyy-MM-dd"
          placeholder="请选择结算时间">
        </el-date-picker>
      </el-form-item>


      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['admin:storeSettlement:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="storeSettlementList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="id" align="center" prop="id" v-if="false" />
      <el-table-column label="商户id" align="center" prop="storeId" />
      <el-table-column label="金额" align="center" prop="amount" />
      <el-table-column label="结算类型" align="center" prop="settlementType" />
      <el-table-column label="申请用户" align="center" prop="settlementName" />
      <!-- <el-table-column label="结算状态" align="center" prop="accountStatus">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.accountStatus == '1'" type="success" effect="plain" size="mini">
            已到账
          </el-tag>
          <el-tag v-if="scope.row.accountStatus == '0'" type="danger" effect="plain" size="mini">
            未到账
          </el-tag>
        </template>
      </el-table-column> -->
      <el-table-column label="审核状态" align="center" prop="auditStatus">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.auditStatus == '0'" effect="plain" size="mini">
            待审核
          </el-tag>
          <el-tag v-if="scope.row.auditStatus == '1'" type="success" effect="plain" size="mini">
            审核通过
          </el-tag>
          <el-tag v-if="scope.row.auditStatus == '2'" type="danger" effect="plain" size="mini">
            审核失败
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审核时间" align="center" prop="auditTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.auditTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="商户备注" align="center" prop="mark" />
      <el-table-column label="平台备注" align="center" prop="platformMark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-more-outline" @click="handleView(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改商家结算记录对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="商户id" prop="storeId">
          <el-input v-model="form.storeId" placeholder="请输入商户id" disabled />
        </el-form-item>
        <!-- <el-form-item label="结算单号" prop="orderIds">
          <el-input v-model="form.orderIds" type="textarea" placeholder="请输入内容" disabled />
        </el-form-item> -->
        <el-form-item label="金额" prop="amount">
          <el-input v-model="form.amount" placeholder="请输入金额" disabled />
        </el-form-item>
        <el-form-item label="申请用户" prop="settlementName">
          <el-input v-model="form.settlementName" placeholder="请输入结算姓名" disabled />
        </el-form-item>
        <el-form-item label="商户备注" prop="mark">
          <el-input v-model="form.mark" placeholder="请输入商户备注" disabled />
        </el-form-item>
        <el-tabs v-model="form.settlementType">
          <el-tab-pane label="银行卡" name="bank" disabled>
            <el-form-item label="结算银行">
              <el-input v-model="form.settlementBank" placeholder="请输入结算银行" disabled />
            </el-form-item>
            <el-form-item label="结算银行卡号">
              <el-input v-model="form.settlementBankCard" placeholder="请输入结算银行卡号" disabled />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="支付宝" name="aliPay" disabled>
            <el-form-item label="支付宝账号">
              <el-input v-model="form.alipayAccount" placeholder="请输入支付宝账号" disabled />
            </el-form-item>
          </el-tab-pane>
          <el-tab-pane label="微信" name="wechatPay" disabled>
            <el-form-item label="微信号">
              <el-input v-model="form.wechatNo" placeholder="请输入微信号" disabled />
            </el-form-item>
          </el-tab-pane>
        </el-tabs>
        <el-form-item label="结算凭证" prop="settlementProof">
          <image-upload :value="form.settlementProof" @input="qrcodeUp" :limit="1" :fileSize="20"></image-upload>
        </el-form-item>
        <el-form-item label="拒绝原因" prop="refusalReason">
          <el-input v-model="form.refusalReason" placeholder="拒绝原因" />
        </el-form-item>


        <el-form-item label="平台备注" prop="platformMark">
          <el-input v-model="form.platformMark" placeholder="平台备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button v-if="form.auditStatus == '0'" type="primary" @click="handleAudit(true)">结算</el-button>
        <el-button  v-if="form.auditStatus == '0'" type="danger" @click="handleAudit(false)">拒绝</el-button>
        <el-button type="info" @click="open = false">关闭</el-button>

        <!-- <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button> -->
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listStoreSettlement, getStoreSettlement, delStoreSettlement, addStoreSettlement, updateStoreSettlement,closeSettlement } from "@/api/admin/storeSettlement";
import ImageUpload from "@/components/ImageUpload"
export default {
  name: "StoreSettlement",
  components: {
    ImageUpload,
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
      // 商家结算记录表格数据
      storeSettlementList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        storeId: undefined,
        orderIds: undefined,
        amount: undefined,
        settlementType: undefined,
        settlementName: undefined,
        settlementBank: undefined,
        settlementBankCard: undefined,
        alipayAccount: undefined,
        wechatNo: undefined,
        paymentCode: undefined,
        accountStatus: undefined,
        settlementProof: undefined,
        settlementTime: undefined,
        auditStatus: undefined,
        refusalReason: undefined,
        auditId: undefined,
        auditTime: undefined,
        mark: undefined,
        platformMark: undefined,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        storeId: [
          { required: true, message: "商户id不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询商家结算记录列表 */
    getList() {
      this.loading = true;
      listStoreSettlement(this.queryParams).then(response => {
        this.storeSettlementList = response.rows;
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
        orderIds: undefined,
        amount: undefined,
        settlementType: undefined,
        settlementName: undefined,
        settlementBank: undefined,
        settlementBankCard: undefined,
        alipayAccount: undefined,
        wechatNo: undefined,
        paymentCode: undefined,
        accountStatus: undefined,
        settlementProof: undefined,
        settlementTime: undefined,
        auditStatus: undefined,
        refusalReason: undefined,
        auditId: undefined,
        auditTime: undefined,
        mark: undefined,
        platformMark: undefined,
        createTime: undefined,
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
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加商家结算记录";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.loading = true;
      this.reset();
      const id = row.id || this.ids
      getStoreSettlement(id).then(response => {
        this.loading = false;
        this.form = response.data;
        this.open = true;
        this.title = "修改商家结算记录";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.buttonLoading = true;
          if (this.form.id != null) {
            updateStoreSettlement(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            }).finally(() => {
              this.buttonLoading = false;
            });
          } else {
            addStoreSettlement(this.form).then(response => {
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
      this.$modal.confirm('是否确认删除商家结算记录编号为"' + ids + '"的数据项？').then(() => {
        this.loading = true;
        return delStoreSettlement(ids);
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
      this.download('admin/storeSettlement/export', {
        ...this.queryParams
      }, `storeSettlement_${new Date().getTime()}.xlsx`)
    },
    handleView(row) {
      this.form = row;
      this.open = true;
      this.title = "结算详情";
    },
    handleAudit(flag) {
      if (flag) {
        if (this.form.settlementProof && this.form.settlementProof.length > 0) {
          this.form.auditStatus = 1
          closeSettlement(this.form);
          this.open = false;
        } else {
          this.$modal.msgError("请上传结算凭证");
        }
      } else {
        if (this.form.refusalReason && this.form.refusalReason.length > 0) {
          this.form.auditStatus = 2
          closeSettlement(this.form);
          this.open = false;
        } else {
          this.$modal.msgError("请填写拒绝原因");
        }
      }
      
    },
    qrcodeUp(val) {
      console.log("val",val)
      for (let i in val) {
        this.form.settlementProof = val[i].url.replace("/xydj-admin", "");
      }
    }
  }
};
</script>
