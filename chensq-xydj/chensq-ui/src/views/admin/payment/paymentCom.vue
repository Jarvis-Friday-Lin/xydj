<template>
  <div>
    <el-dialog title="缴费记录" :visible.sync="payTable" width="700px" append-to-body>
      <el-table v-loading="payLoading" :data="payList" height="400">
        <el-table-column label="类型" align="center" prop="type" width="250" :show-overflow-tooltip="true"/>
        <el-table-column label="缴费金额" align="center" prop="price" :show-overflow-tooltip="true"/>
        <el-table-column label="缴费时间" align="center" prop="payDate" :show-overflow-tooltip="true"/>
        <el-table-column align="right">
          <template slot="header" slot-scope="scope">
            <el-button size="mini" type="primary" :loading="buttonLoading" @click="handleAddPay">添 加</el-button>
          </template>
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-delete" :loading="buttonLoading" @click="handleDelPay(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog title="添加缴费记录" :visible.sync="payment" width="500px" append-to-body>
      <el-form ref="form" :model="payForm" label-width="80px">
        <el-form-item label="缴费类型" prop="type">
          <el-select v-model="payForm.type" placeholder="请选择缴费类型">
            <el-option :label="item.name" :value="item.name" v-for="(item,index) in payTypeList" :key="index"/>
          </el-select>
        </el-form-item>
        <el-form-item label="缴费金额" prop="price">
          <el-input-number controls-position="right" :min="0" :precision="2" :max="99999" v-model="payForm.price"/>
        </el-form-item>
        <el-form-item label="缴费时间" prop="payDate">
          <el-date-picker
            v-model="payForm.payDate"
            type="date"
            format="yyyy年MM月dd日"
            value-format="yyyy-MM-dd"
            placeholder="选择日期">
          </el-date-picker>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getByUserId, addRecord, delRecord } from '@/api/admin/payment'
import {
  getCommunity
} from '@/api/admin/community'
import { parseTime } from '@/utils/ruoyi'

export default {
  name: 'paymentCom',
  data() {
    return {
      buttonLoading: false,
      //缴费
      payLoading: true,
      payment: false,
      payTable: false,
      payList: [],
      payTypeList:[],
      payForm: {},
      curUserId: null
    }
  },
  methods: {
    init(userId){
      this.payLoading = true
      getByUserId(userId).then(res => {
        if (res.data) {
          this.payList = res.data.record
        } else {
          this.payList = []
        }
      }).finally(() => this.payLoading = false)
    },
    getPayType(communityId){
      this.payTypeList = []
      getCommunity(communityId).then(response => {
        this.payTypeList = response.data.payList;
      });
    },
    //缴费
    open(row) {
      if (!row.id) return
      this.reset()
      this.curUserId = row.id
      this.payTable = true
      this.init(row.id)
      this.getPayType(row.cmyId)
    },
    handleAddPay() {
      this.payment = true
      this.reset()
    },
    handleDelPay(row) {
      const data = {
        id: row.id,
        userId: this.curUserId
      }
      this.buttonLoading = true
      delRecord(data).then(res => {
        this.$modal.msgSuccess('操作成功')
        this.buttonLoading = false
        this.init(this.curUserId)
      })
    },
    submitForm() {
      if (!this.vailFrom()) {
        this.$modal.msgError('请正确填写表单')
        return
      }
      const data = {
        userId: this.curUserId,
        record: [this.payForm]
      }
      addRecord(data).then(res => {
        this.$modal.msgSuccess('操作成功')
        this.payment = false
        this.init(this.curUserId)
      })
    },
    vailFrom() {
      if (this.payForm.type.length <= 0){
        return false
      }
      if (this.payForm.price <= 0){
        return false
      }
      try {
        const date = new Date(this.payForm.payDate)
        return date.getFullYear() > 0
      }catch (e){
        return false
      }

    },
    cancel() {
      this.payment = false
      this.reset()
    },
    reset() {
      const now = parseTime(new Date(),'{y}-{m}-{d}')
      console.log('nowDate>>>>',now)
      this.payForm = {
        type: '',
        price: 0,
        payDate: now
      }
    }
  }
}

</script>
