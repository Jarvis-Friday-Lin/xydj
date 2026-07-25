<template>
  <div class="index-boss-model3">
    <el-row :gutter="20">
      <el-col :xs="20" :sm="20" :lg="12">
        <div class="content-bg" v-loading="lineChartLoading">
          <div class="title1">
            <div>
              订单金额统计
              <span
                style=" font-size: 12px;margin-left: 12px;font-weight: normal;color: #a3a3a3;">只包含已支付和已完成的订单付款金额</span>
            </div>
            <span style=" font-size: 16px;">
              总计：￥{{ allSumAmount / 100 }}
            </span>
          </div>
          <div id="orderLineChart" style="width: 100%; height: 258px; margin-top: 18px"></div>
        </div>
      </el-col>
      <el-col :xs="20" :sm="20" :lg="12">
        <div class="content-bg" v-loading="pieChartLoading">
          <div class="title">订单状态比例</div>
          <div id="orderPieChart" style="width: 100%; height: 258px; margin-top: 18px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from "echarts";
export default {
  props: {
    orderList: {
      type: Array,
      default: () => {
        return []
      }
    },
  },
  mounted() {
    this.dataHandler();
  },
  watch: {
    orderList(val) {
      console.log("watch--orderList", val)
      this.dataHandler()
    }
  },
  data() {
    return {
      lineChartLoading: false,
      pieChartLoading: false,
      proportionOfPopulationTime: new Date(),
      proportionOfPopulationIcon: "el-icon-caret-bottom",
      allSumAmount: 0,
    };
  },
  methods: {
    dataHandler() {
      // console.log("orderList",this.orderList)
      const grouped = {};
      const statusGrouped = {};
      this.orderList.forEach(item => {
        const day = item.createTime.substring(0, 10);
        const status = item.orderStatus;
        if (!grouped[day]) {
          grouped[day] = [];
        }
        grouped[day].push(item);

        if (!statusGrouped[status]) {
          statusGrouped[status] = [];
        }
        statusGrouped[status].push(item);


      });
      const data1 = []
      const data2 = []
      //遍历对象属性
      this.allSumAmount = 0;
      console.log("grouped", grouped)
      Object.keys(grouped).forEach(key => {
        // console.log(key)
        let sumAmount = 0;
        grouped[key].forEach(order => {
          if (order.orderStatus == '2' || order.orderStatus == '1') {
            sumAmount += order.realPayAmount
          }
        })
        data1.unshift(key.substring(5, 10));
        data2.unshift(sumAmount / 100);
        this.allSumAmount += sumAmount;
      })
      this.initLineChart(data1, data2);

      const data3 = []
      const data4 = []
      Object.keys(statusGrouped).forEach(key => {
        data3.push(this.getorderStatusLabel(key));
        data4.push({ value: statusGrouped[key].length + 1, name: this.getorderStatusLabel(key), itemStyle: { color: this.getOrderStatusColor(key) } })
      })
      // console.log("data3",data3)
      // console.log("data4",data4)
      this.initPicChart(data3, data4);

    },
    async initLineChart(data1, data2) {
      this.lineChartLoading = true;
      var option = {
        tooltip: {
          trigger: "axis",
        },
        grid: {
          top: "8%",
          left: "3%",
          right: "4%",
          bottom: "3%",
          containLabel: true,
        },
        xAxis: {
          type: "category",
          data: data1,
          axisLabel: {
            color: "#4E5969",
            textStyle: {
              fontSize: 12,
            },
          },
          axisLine: {
            show: false,
            lineStyle: {
              color: "rgba(223, 223, 223, 1)",
            },
          },
        },
        yAxis: {
          type: "value",
        },
        series: [
          {
            data: data2,
            type: "line",
            lineStyle: {
              color: "#00408E",
            },
          },
        ],
      };
      const myChart = echarts.init(document.getElementById("orderLineChart"));
      option && myChart.setOption(option);
      this.lineChartLoading = false;
      window.addEventListener("resize", () => {
        myChart.resize();
      });
    },
    async initPicChart(data1, data2) {
      this.pieChartLoading = true;
      var option = {
        tooltip: {
          trigger: 'item',
          formatter: "{b} : {c} ({d}%)"
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'top',
          data: data2.map(item => item.name)
        },
        series: [
          {
            colorBy: "data",
            type: 'pie',
            radius: ['50%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: false,
              position: 'center'
            },
            labelLine: {
              show: false
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '30',
                fontWeight: 'bold'
              }
            },
            data: data2
          }
        ],
      };
      const myChart = echarts.init(
        document.getElementById("orderPieChart")
      );
      option && myChart.setOption(option);
      this.pieChartLoading = false;
      window.addEventListener("resize", () => {
        myChart.resize();
      });
    },
    getorderStatusLabel(status) {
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
    getOrderStatusColor(status) {
      if (status === '0') {
        return '#2b7564';
      } else if (status === '1') {
        return '#45c7a9';
      } else if (status === '2') {
        return "#07ad49";
      } else if (status === '3') {
        return '#9767d1';
      } else if (status === '4') {
        return '#5045b6';
      } else if (status === '5') {
        return '#763eaf';
      } else if (status === '6') {
        return '#351d4c';
      } else if (status === '7') {
        return '#4b36a1';
      } else {
        return '#888888';
      }
    }
  },
};
</script>

<style lang="scss" scoped>
.index-boss-model3 {
  margin-top: 20px;
  // color: #9767d1;
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.title1 {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: space-around;
}
</style>
