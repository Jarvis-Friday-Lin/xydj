<template>
  <el-dialog :title="odTitle" :visible.sync="odShow" width="500px" append-to-body :show-close="false">
    <div class="seatNum" v-if="odData.orderType == '2' && odData.linkZoneName">
      {{ odData.linkZoneName }}号桌
    </div>
    <el-descriptions class="margin-top" :column="2" size="medium" v-if="odData">
      <el-descriptions-item label="订单id">{{ odData.id }}</el-descriptions-item>
      <el-descriptions-item label="用户id">{{ odData.userId }}</el-descriptions-item>
      <el-descriptions-item label="商店" v-if="odData.store">{{ odData.store.storeName }}</el-descriptions-item>
      <el-descriptions-item label="订单类型">
        <el-tag :type="getorderTypeTagType(odData.orderType)" effect="plain" size="mini">
          {{ getorderTypeTagLabel(odData.orderType) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="订单状态">
        <el-tag :type="getorderStatusTagType(odData.orderStatus)" effect="plain" size="mini">
          {{ getorderStatusTagLabel(odData.orderStatus) }}
        </el-tag>
      </el-descriptions-item>

      <el-descriptions-item label="商品总价">{{ odData.totalAmount / 100 }}</el-descriptions-item>
      <el-descriptions-item label="商品总数">{{ odData.totalGoods }}</el-descriptions-item>
      <el-descriptions-item label="实际付款" v-if="odData.payType">{{ odData.realPayAmount / 100 }}</el-descriptions-item>
      <el-descriptions-item label="付款方式" v-if="odData.payType">
        <el-tag :type="getPayTypeTagType(odData.payType)" effect="plain" size="mini">
          {{ getPayTypeTagLabel(odData.payType) }}
        </el-tag>
      </el-descriptions-item>

      <el-descriptions-item label="用户备注">{{ odData.remark }}</el-descriptions-item>
      <el-descriptions-item label="下单时间" v-if="odData.createTime">{{ odData.createTime }}</el-descriptions-item>
      <el-descriptions-item label="预约时间" v-if="odData.reservationTime">{{ odData.reservationTime
      }}</el-descriptions-item>
      <el-descriptions-item label="完成时间" v-if="odData.completeTime">{{ odData.completeTime }}</el-descriptions-item>
      <el-descriptions-item label="取消时间" v-if="odData.cancelTime">{{ odData.cancelTime }}</el-descriptions-item>
      <el-descriptions-item label="付款时间" v-if="odData.payTime">{{ odData.payTime }}</el-descriptions-item>
      <el-descriptions-item label="退款原因" v-if="odData.refundReason">{{ odData.refundReason }}</el-descriptions-item>
      <el-divider></el-divider>
      <el-descriptions-item label="收货姓名" v-if="odData.orderType == '0' && odData.linkName">{{ odData.linkName
      }}</el-descriptions-item>
      <el-descriptions-item label="收货电话" v-if="odData.orderType == '0' && odData.linkPhone">{{ odData.linkPhone
      }}</el-descriptions-item>
      <el-descriptions-item label="收货地址" v-if="odData.orderType == '0' && odData.linkAddress">{{ odData.linkAddress
      }}</el-descriptions-item>
      <el-descriptions-item label="楼栋号" v-if="odData.orderType == '0' && odData.linkZoneName">{{ odData.linkZoneName
      }}</el-descriptions-item>
      <el-descriptions-item label="预约电话" v-if="odData.orderType == '1' && odData.linkPhone">{{ odData.linkPhone
      }}</el-descriptions-item>


    </el-descriptions>
    <el-divider></el-divider>
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>订单商品</span>
        <el-button style="float: right; padding: 3px 0" type="text" @click="printOrder">打印</el-button>
      </div>
      <div v-for="goods, index in odData.orderGoodsList" :key="index" class="box-card-item">
        <el-tag type="info">
          {{ goods.goodsName }} {{ skuFormatter(goods.goodsProps) }}
        </el-tag>
        ×{{ goods.totalNum }} ￥{{ (goods.totalPrice / 100).toFixed(2) }}
      </div>
      <el-divider></el-divider>
      <div style="text-align: end;">
        <span>
          总计: ×{{ odData.totalGoods }} ￥{{ (odData.totalAmount / 100).toFixed(2) }}
        </span>
      </div>
    </el-card>
    <div slot="footer" class="dialog-footer">
      <div v-if="odData.orderStatus == '4'">
        <el-button @click="handlerRefund(odData, true)" type="success">同意退款</el-button>
        <el-button @click="handlerRefund(odData, false)" type="danger">拒绝退款</el-button>
        <el-button @click="cancel">关 闭</el-button>
      </div>
      <!-- <el-button :loading="buttonLoading" type="primary" @click="submitForm">确 定</el-button> -->
      <el-button v-else @click="cancel">确 定</el-button>
    </div>
  </el-dialog>
</template>
<script>
import { mapState } from 'vuex';
import axios from 'axios';
import { orderPrint, refundOrder } from '@/api/admin/order'
export default {
  name: "OrderDialog",
  computed: {
    ...mapState("csq", ['odShow', 'odData', 'odTitle', 'callback']),
  },
  data() {
    return {
      //是否刷新
      reflesh: false,
    };
  },
  methods: {
    cancel() {
      console.log("ces");
      this.$store.dispatch('csq/setOdShow', false)
      this.$store.dispatch('csq/rmOdData')
      if (this.reflesh) {
        this.$store.dispatch('csq/triggerCallback')
        this.reflesh = false;
      }
      // this.callback();
      this.$store.dispatch('csq/rmCallback')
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
        return '退款成功';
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
    async handlerRefund(val, flag) {
      this.reflesh = true
      let data = {
        id: val.id
      }
      console.log("flag", flag);
      if (flag) {
        //同意退款
        data.flag = "success"
      } else {
        data.flag = "fail"
        //拒绝退款
      }
      let res = await refundOrder(data)
      console.log("res", res);
      this.cancel();
    },
    skuFormatter(val) {
      let skuList = JSON.parse(val);
      let str;
      for (sku in skuList) {
        str = str + sku.specValue + " "
      }
      return str;
    },
    async printOrder() {
      const that = this;
      orderPrint(this.odData.id).then(res => {
        that.$modal.msgSuccess("打印结果："+res.data)
      }).catch(res => {
        that.$modal.msgError("打印机失败")
      })
      // const res = await axios.post('http://localhost:21795/print/order', this.odData).catch(
      //   function (error) {
      //     that.$modal.msgError("打印机连接失败")
      //   });
    }
  },
}
</script>
<style scoped>
.box-card-item {
  margin: 5px 0;
}

.seatNum {
  text-align: center;
  font-size: 24px;
  margin-bottom: 24px;
  margin-top: -40px;
}
</style>
