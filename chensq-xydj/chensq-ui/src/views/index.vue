<template>
  <div class="app-container home" v-loading="loading">
    <blockquote class="text-warning" style="font-size: 14px">
      小业到家后台管理系统
    </blockquote>
    <div v-hasPermi="['admin:home:show']">
      <order-panel :todayOrder="todayOrder" :yestOrder="yestOrder" :weekOrder="weekOrder"
        :monthOrder="monthOrder"></order-panel>
      <div>
        <div class="countTop">
          <div style="font-size: 24px; font-weight: bold;">统计</div>
          <div class="searchDiv">
            <el-select v-model="queryParams.storeId" placeholder="请选择" @change="changeSearch">
              <el-option label="全部" :value="''" />
              <el-option v-for="(value, key) in storeList" :key="key" :label="value.storeName" :value="key" />
            </el-select>
            <div style="width: 10px;"></div>
            <el-date-picker v-model="daterangeCreateTime" style="width: 240px" value-format="yyyy-MM-dd HH:mm:ss"
              type="daterange" range-separator="-" start-placeholder="开始日期" end-placeholder="结束日期"
              :default-time="['00:00:00', '23:59:59']" @change="changeSearch">
            </el-date-picker>
            <div style="width: 10px;"></div>
            <el-button icon="el-icon-refresh" size="mini" circle @click="resetQuery"></el-button>
          </div>
        </div>

        <order-chart :orderList="orderList" v-if="orderList && orderList.length > 0"></order-chart>
      </div>
    </div>
  </div>
</template>
<script type="text/javascript" src="https://api.map.baidu.com/api?v=1.0&type=webgl&ak=zew9Vx6VQBPpwNfFcL5O6wvKIjr7kYGG"></script>
<script>
import orderChart from './admin/dashboard/orderChart'
import orderPanel from './admin/dashboard/orderPanel'
import { listOrder} from "@/api/admin/order";
import { formatDate } from '@/utils/index'
import { checkPermi, checkRole } from "@/utils/permission"; // 权限判断函数
export default {
  name: "Index",
  data() {
    return {
      // 版本号
      version: "4.6.0",
      printers: [],
      selectedPrinter: null,
      orderList: [],
      loading: false,
      queryParams: {
        pageNum: 1,
        pageSize: 1000,
        orderByColumn: "createTime",
        isAsc: "desc",
        storeId: '',
      },
      daterangeCreateTime: [],
      storeList: {},
      init: false,
      todayOrder: 0,
      yestOrder: 0,
      weekOrder: 0,
      monthOrder: 0,
    };
  },
  components: {
    orderChart,
    orderPanel
  },
  mounted() {
    if (checkPermi(['admin:home:show'])){
      this.getOrderlist();
    }
  },
  methods: {
    getOrderlist(){
      this.loading = true;

      this.queryParams.params = {};
      if (null != this.daterangeCreateTime && '' != this.daterangeCreateTime) {
        console.log("beginCreatTime",this.daterangeCreateTime[0])
        console.log("endCreateTime",this.daterangeCreateTime[1])
        this.queryParams.params["beginCreateTime"] = this.daterangeCreateTime[0];
        this.queryParams.params["endCreateTime"] = this.daterangeCreateTime[1];
      }else{
        let nowDate = new Date();
        let monthAgoDate = new Date(nowDate);
        monthAgoDate.setDate(nowDate.getDate()-30)
        this.queryParams.params["beginCreateTime"] = formatDate(monthAgoDate);
        this.queryParams.params["endCreateTime"] = formatDate(nowDate);
      }
      listOrder(this.queryParams).then(response => {
        this.orderList = response.rows;
        this.numFliter();
        console.log("res", response);
        // this.total = response.total;
        this.loading = false;
        response.rows.forEach(item => {
          this.storeList[item.storeId] = item.store;
        })
        console.log("res", this.storeList);
      });

    },
    goTarget(href) {
      window.open(href, "_blank");
    },
    resetQuery() {
      this.daterangeCreateTime = [];
      this.queryParams.storeId = '',
      this.resetForm("queryForm");
      this.getOrderlist();
    },
    changeSearch(val){
      this.getOrderlist()
    },
    numFliter(){
      if (this.init) {
        return;
      }
      this.init = true;
      this.todayOrder = 0;
      this.yestOrder = 0;
      this.weekOrder = 0;
      this.monthOrder = this.orderList.length;
      let dateStrList = [];
      let nowDate = new Date();
      let monthAgoDate = new Date(nowDate);
      // monthAgoDate.setDate(nowDate.getDate()-30)
      for (let index = 1; index < 8; index++) {
        let dateStr = formatDate(monthAgoDate).substring(0, 10);
        dateStrList.push(dateStr);
        monthAgoDate.setDate(monthAgoDate.getDate()-1)
      }
      console.log("dateStrList",dateStrList)

      this.orderList.forEach(item => {
          const orderDateStr = item.createTime.substring(0, 10);
          let index = dateStrList.indexOf(orderDateStr)
          if( index != -1){
            this.weekOrder++;
            if (index == 0) {
              this.todayOrder++;
            }
            if (index == 1) {
              this.yestOrder++;
            }
          }
        })
    }
  },
};
</script>

<style scoped lang="scss">
.home {
  blockquote {
    padding: 10px 20px;
    margin: 0 0 20px;
    font-size: 17.5px;
    border-left: 5px solid #eee;
  }

  hr {
    margin-top: 20px;
    margin-bottom: 20px;
    border: 0;
    border-top: 1px solid #eee;
  }

  .col-item {
    margin-bottom: 20px;
  }

  ul {
    padding: 0;
    margin: 0;
  }

  font-family: "open sans",
  "Helvetica Neue",
  Helvetica,
  Arial,
  sans-serif;
  font-size: 13px;
  color: #676a6c;
  overflow-x: hidden;

  ul {
    list-style-type: none;
  }

  h4 {
    margin-top: 0px;
  }

  h2 {
    margin-top: 10px;
    font-size: 26px;
    font-weight: 100;
  }

  p {
    margin-top: 10px;

    b {
      font-weight: 700;
    }
  }

  .update-log {
    ol {
      display: block;
      list-style-type: decimal;
      margin-block-start: 1em;
      margin-block-end: 1em;
      margin-inline-start: 0;
      margin-inline-end: 0;
      padding-inline-start: 40px;
    }
  }

  .countTop {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

  }
  .searchDiv{
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>

