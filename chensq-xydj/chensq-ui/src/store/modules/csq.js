const state = {
  odShow: false,
  odData: {},
  odTitle: "",
  callback: null,
};
const mutations = {
  SET_ODSHOW: (state, data) => {
    state.odShow = data;
  },
  SET_ODDATA: (state, data) => {
    state.odData = data;
  },
  SET_ODTITLE: (state, data) => {
    state.odTitle = data;
  },
  RM_ODDATA: (state) => {
    state.odData = {};
  },
  SET_CALLBACK: (state, data) => {
    state.callback = data;
  },
  RM_CALLBACK: (state, data) => {
    state.callBack = {};
  },
};

const actions = {
  // 设置订单详情弹窗
  setOdShow({ commit }, data) {
    commit("SET_ODSHOW", data);
  },
  // 设置订单详情数据
  setOdData({ commit }, data) {
    commit("SET_ODDATA", data);
  },
  setOdTitle({ commit }, data) {
    commit("SET_ODTITLE", data);
  },
  // 清空订单详情数据
  rmOdData({ commit }) {
    commit("RM_ODDATA");
  },
  setCallback({ commit }, callback) {
    commit("SET_CALLBACK", callback);
  },
  triggerCallback({ state }) {
    if (typeof state.callback === "function") {
      state.callback();
    }
  },
  rmCallback({ commit }) {
    commit("RM_CALLBACK");
  },
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
