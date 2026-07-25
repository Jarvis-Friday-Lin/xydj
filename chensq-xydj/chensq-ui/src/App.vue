<template>
  <div id="app">
    <router-view />
    <theme-picker />
    <order-dialog></order-dialog>
  </div>
</template>

<script>
import ThemePicker from "@/components/ThemePicker";
import { getToken } from '@/utils/auth'
import { mapActions } from 'vuex'
import axios from 'axios';
import OrderDialog from '@/components/OrderDialog';
import { getOrderAndStore } from "@/api/admin/order"
export default {
  name: "App",
  components: { ThemePicker, OrderDialog },
  metaInfo() {
    return {
      title: this.$store.state.settings.dynamicTitle && this.$store.state.settings.title,
      titleTemplate: title => {
        return title ? `${title} - ${process.env.VUE_APP_TITLE}` : process.env.VUE_APP_TITLE
      }
    }
  },
  data() {
    return {
      limitConnect: 0,
      baseURL: process.env.VUE_APP_BASE_API,
      ws: null,
      heartBeatTimer: null,
      heartBeatInterval: 60000,
    };
  },
  async mounted() {
    let flag = false
    var timer = setInterval(() => {
      if (getToken()) {
        flag = true;
        clearInterval(timer)
      }
      console.log("未登录继续");
      this.start(flag)
    }, 5000)
    // timer;
  },
  beforeDestroy() {

  },
  methods: {
    ...mapActions(['GetInfo']),
    start(flag) {
      if (flag) {
        console.log("登录停止");
        this.initializeSpeechSynthesis();
        this.initWebsocket()
      }
    },
    initializeSpeechSynthesis() {
      // 检查浏览器是否支持SpeechSynthesis
      if ('speechSynthesis' in window) {
        // 确保在获取语音列表之前进行异步操作
        console.log('Web Speech API初始化完成');
      } else {
        // 浏览器不支持Web Speech API
        console.log('浏览器不支持Web Speech API');
      }
    },
    // 其他方法...
    initWebsocket() {

      let that = this;
      let userId = this.$store.state.user.userId
      // let userId = ''
      if (userId == null || userId == '' || userId == undefined) {
        this.GetInfo()
        userId = this.$store.state.user.userId

      }
      console.log("当前用户id:", userId);
      this.ws = new WebSocket('wss://www.xiaoyedaojia.com' + this.baseURL + '/ws?userId=' + userId);
      // var ws = new WebSocket('ws:/127.0.0.1:8989/ws?userId=' + userId);
      // 获取连接状态
      console.log('ws连接状态：' + that.ws.readyState);
      //监听是否连接成功
      this.ws.onopen = function () {
        console.log('ws连接状态：' + that.ws.readyState);
        that.limitConnect = 0;
        //连接成功则发送一个数据
        that.startHeartBeat();
      }
      // 接听服务器发回的信息并处理展示
      this.ws.onmessage = function (data) {
        that.restartHeartBeat();
        console.log('接收到来自服务器的消息：');
        console.log(data);
        // console.log(data.data);
        if (data.data != "pong") {
          let res = JSON.parse(data.data)
          console.log(res);
          that.showOrderDialog(res);
        }
      }
      // 监听连接关闭事件
      this.ws.onclose = function () {
        // 监听整个过程中websocket的状态
        console.log('ws连接状态：' + that.ws.readyState);
        // that.reconnect();
      }
      // 监听并处理error事件
      this.ws.onerror = function (error) {
        console.log("连接出错", error);
        that.reconnect();
      }
    },
    reconnect() {
      this.limitConnect++;
      console.log("重连第" + this.limitConnect + "次");
      setTimeout(() => {
        this.initWebsocket();
      }, 2000);
    },
    showOrderDialog(val) {
      let that = this;
      if (val.type === "newOrder") {
        const message = new SpeechSynthesisUtterance(val.msg);
        window.speechSynthesis.speak(message);
        getOrderAndStore(val.orderId).then(res => {
          console.log("res", res);
          this.$store.dispatch('csq/setOdShow', true)
          this.$store.dispatch('csq/setOdData', res.data)
          this.$store.dispatch('csq/setOdTitle', "订单下单")
          axios.post('http://localhost:21795/print/order', res.data).then(res => {

          }).catch(
            function (error) {
              that.$modal.msgError("打印机连接失败")
            });
        })
      } else if (val.type === "refundOrder") {
        this.$notify({
          title: '订单退款',
          // position: 'bottom-right',
          dangerouslyUseHTMLString: true,
          message: `<p>您有一条新的退款订单，订单id:<i>${val.orderId}</i></p><p>点击查看</p>`,
          onClick: () => that.jumpOrdetails(val.orderId)
        });
      }
    },
    jumpOrdetails(orderId) {
      console.log("点击了，通知查看");
      if (orderId) {
        getOrderAndStore(orderId).then(res => {
          console.log("res", res);
          this.$store.dispatch('csq/setOdShow', true)
          this.$store.dispatch('csq/setOdData', res.data)
          this.$store.dispatch('csq/setOdTitle', "订单退款")
        })
        // this.$router.push({ path: "/order/list", query: { orderId} });
      }
    },
    sendHeartBeat() {
      console.log("ping")
      this.ws.send("ping")
    },
    startHeartBeat() {
      this.sendHeartBeat();
      this.heartBeatTimer = setInterval(this.sendHeartBeat, this.heartBeatInterval)
    },
    restartHeartBeat() {
      clearInterval(this.heartBeatTimer);
      this.heartBeatTimer = setInterval(this.sendHeartBeat, this.heartBeatInterval);
    }
  },

};
</script>
<style scoped>
#app .theme-picker {
  display: none;
}
</style>
