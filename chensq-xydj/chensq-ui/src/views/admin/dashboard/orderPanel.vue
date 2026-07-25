<template>
    <el-row :gutter="40" class="panel-group">
        <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
            <div class="card-panel" @click="toOrder">
                <div class="card-panel-description">
                    <div class="card-panel-text">
                        今日订单数
                    </div>
                    <count-to :start-val="0" :end-val="todayOrder" :duration="2600" class="card-panel-num" />
                </div>
            </div>
        </el-col>
        <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
            <div class="card-panel" @click="toOrder">
                <div class="card-panel-description">
                    <div class="card-panel-text">
                        昨日订单数
                    </div>
                    <count-to :start-val="0" :end-val="yestOrder" :duration="3000" class="card-panel-num" />
                </div>
            </div>
        </el-col>
        <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
            <div class="card-panel" @click="toOrder">
                <div class="card-panel-description">
                    <div class="card-panel-text">
                        近七天订单数
                    </div>
                    <count-to :start-val="0" :end-val="weekOrder" :duration="3200" class="card-panel-num" />
                </div>
            </div>
        </el-col>
        <el-col :xs="12" :sm="12" :lg="6" class="card-panel-col">
            <div class="card-panel" @click="toOrder()">
                <div class="card-panel-description">
                    <div class="card-panel-text">
                        近30天订单数
                    </div>
                    <count-to :start-val="0" :end-val="monthOrder" :duration="3600" class="card-panel-num" />
                </div>
            </div>
        </el-col>
    </el-row>
</template>
<script>
import CountTo from 'vue-count-to'
export default {
    components: {
        CountTo
    },
    props: {
        todayOrder: {
            type: Number,
            default: 0
        },
        yestOrder: {
            type: Number,
            default: 0
        },
        weekOrder: {
            type: Number,
            default: 0
        },
        monthOrder: {
            type: Number,
            default: 0
        },
    },
    mounted() {

    },
    methods:{
        toOrder(){
            this.$router.push({ path: "/order/order"});
        },
    }
}
</script>
  
<style rel="stylesheet/scss" lang="scss" scoped>
.panel-group {
    margin-top: 18px;

    .card-panel-col {
        margin-bottom: 32px;
    }

    .card-panel {
        height: 108px;
        cursor: pointer;
        font-size: 12px;
        position: relative;
        overflow: hidden;
        color: #666;
        background: #1890ff;
        box-shadow: 4px 4px 40px rgba(0, 0, 0, .05);
        border-color: rgba(0, 0, 0, .05);



        .icon-people {
            color: #40c9c6;
        }

        .icon-message {
            color: #36a3f7;
        }

        .icon-money {
            color: #f4516c;
        }

        .icon-shopping {
            color: #34bfa3
        }

        .card-panel-icon-wrapper {
            float: left;
            margin: 14px 0 0 14px;
            padding: 16px;
            transition: all 0.38s ease-out;
            border-radius: 6px;
        }

        .card-panel-icon {
            float: left;
            font-size: 48px;
        }

        .card-panel-description {
            // float: right;
            text-align: center;
            font-weight: bold;
            margin: 26px;
            // margin-left: 0px;

            .card-panel-text {
                line-height: 18px;
                color: #fff;
                font-size: 16px;
                margin-bottom: 12px;
            }

            .card-panel-num {
                font-size: 20px;
                color: #fff;
            }
        }
    }
}

@media (max-width:275px) {
    .card-panel-description {
        display: none;
    }

    .card-panel-icon-wrapper {
        float: none !important;
        width: 100%;
        height: 100%;
        margin: 0 !important;

        .svg-icon {
            display: block;
            margin: 14px auto !important;
            float: none !important;
        }
    }
}
</style>
  