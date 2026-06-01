<template>
  <div class="tree-view-item">
    <span class="tree-view-left">"4651"</span>
    <div class="tree-view-right">
      <!-- @click.stop="onHandleEditBranchOffice(item)" -->
      <button class="tree-view-operation">
        <img
          src="static/title.jpg"
          alt="编辑"
        />
      </button>
      <!-- @click.stop="onHandleDeleteBranchOffice(item.key)" -->
      <button class="tree-view-operation">
        <img
          src="static/title.jpg"

          alt="删除"
        />
      </button>
    </div>
  </div>

</template>

<script>
  export default {
    name: 'try',
    data() {
      return {
        nowtime: '', //当前日期的时间戳

        clickitem: 0, //点击的时间戳
        clickcount: 0, //点击次数
        starttime: '', //开始时间 数字   默认选中当天日期
        endtime: '', //结束时间 数字

        Year: new Date().getFullYear(),   //日历上的年份
        month: new Date().getMonth() + 1, //日历上的月份
        Day: new Date().getDate(),        //日历上的天份

        nowYear: new Date().getFullYear(),
        nowmonth: new Date().getMonth() + 1,
        nowDay: new Date().getDate(),

        calendarList: [],
      }
    },
    created() {
      this.Draw(this.nowYear, this.nowmonth);

      let time_month = this.nowmonth; //现在的月份
      let time_day = this.nowDay; //现在的天数
      if (this.nowmonth < 10) {
        time_month = 0 + '' + this.nowmonth;
      }
      if (this.nowDay < 10) {
        time_day = 0 + '' + this.nowDay;
      }

      this.nowtime = this.nowYear + '' + time_month + '' + time_day;
      this.starttime = this.nowtime;
      this.endtime = this.nowtime;
    },
    computed: {},

    methods: {

      Draw: function (Year, Month) {

        //日期列表
        var calendar = [];

        //用当月第一天在一周中的日期值作为当月离第一天的天数(获取当月第一天是周几)
        for (var i = 1, firstDay = new Date(Year, Month - 1, 1).getDay(); i <= firstDay; i++) {
          calendar.push("");
        }

        //用当月最后一天在一个月中的日期值作为当月的天数
        for (var i = 1, monthDay = new Date(Year, Month, 0).getDate(); i <= monthDay; i++) {

          let time_month = Month;
          let time_day = i;
          if (Month < 10) {
            time_month = 0 + '' + Month;
          }
          if (i < 10) {
            time_day = 0 + '' + i;
          }

          calendar.push({
            value: i,
            count: Year + '' + time_month + '' + time_day
          })
        }
        this.calendarList = calendar;
        // console.log(calendar)
      },

      last() {
        this.month--;
        if (this.month == 0) {
          this.month = 12;
          this.Year--;
        }

        this.Draw(this.Year, this.month);
      },

      next() {
        this.month++;
        if (this.month == 13) {
          this.month = 1;
          this.Year++;
        }

        this.Draw(this.Year, this.month);
      },


      click(item) {
        this.clickcount++;
        this.clickitem = item;

        //开始日期
        if (this.clickcount % 2 == 1) {
          this.starttime = this.clickitem;
          this.endtime = ''
        } else {
          this.endtime = this.clickitem;
          if (this.starttime > this.endtime) {
            this.endtime = this.starttime;
            this.starttime = this.clickitem;
          }
        }
      },


      firm(){

      },

      cancle(){
        this.starttime = this.nowtime;
        this.endtime = this.nowtime;
      }

    }

  }

</script>

<style scoped lang="scss">

  .tree-view-right {
    display: none;
  }
  .tree-view-item:hover>>>.tree-view-right {
    display: inline;
  }

</style>
