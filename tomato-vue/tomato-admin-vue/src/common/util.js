const isKong = function isKong(str) {
  if (str == '' || str == '&nbsp;' || undefined == str || str == null || str == 'null' || str == 'undefined') {
    return true
  }
  return false
}
// 日期格式化
const dateFormat = function formatTime(date, format) {
  if (typeof (date) === 'string') {
    date = new Date(date)
  }

  var year = date.getFullYear()
  var month = date.getMonth() + 1
  var day = date.getDate()

  var hour = date.getHours()
  var minute = date.getMinutes()
  var second = date.getSeconds()

  if (month < 10) {
    month = '0' + month
  }
  if (day < 10) {
    day = '0' + day
  }
  if (hour < 10) {
    hour = '0' + hour
  }
  if (minute < 10) {
    minute = '0' + minute
  }
  if (second < 10) {
    second = '0' + second
  }

  if (format == 'yyyy') {
    return year
  } else if (format == 'yyyy-mm') {
    return year + '-' + month
  } else if (format == 'yyyy-mm-dd') {
    return year + '-' + month + '-' + day
  } else if (format == 'yyyy-mm-dd hh:mi') {
    return year + '-' + month + '-' + day + ' ' + hour + ':' + minute
  } else if (format == 'yyyy-mm-dd hh:mi:ss') {
    return year + '-' + month + '-' + day + ' ' + hour + ':' + minute + ':' + second
  } else if (format == 'mm-dd') {
    return month + '-' + day
  } else if (format == 'hh24:mi:ss') {
    return hour + ':' + minute + ':' + second
  } else if (format == 'hh24:mi') {
    return hour + ':' + minute
  } else if (format == 'yyyy年mm月dd日') {
    return year + '年' + month + '月' + day + '日'
  } else if (format == 'yyyymmdd') {
    return year + month + day
  } else {
    return year + '-' + month + '-' + day
  }
}

//条件查询 日期初始化 默认查当前一年产生的数据
const initDate = function initDate() {

  let date = new Date()
  date.setFullYear(date.getFullYear())
  date.setMonth(1)
  date.setDate(1)

  let endDate=new Date()
return [dateFormat(date,"yyyy-MM-dd")+" 00:00:00",dateFormat(endDate,"yyyy-MM-dd")+" 23:59:59"]
}
// 日期的前几天或者后几天(Date)
const addDays = function (date, days) {
  if (typeof (date) === 'string') {
    date = new Date(date)
  }
  var newDate = new Date(date.getTime() + days * 24 * 60 * 60 * 1000)
  return newDate
}

const addMonths = function (date, month) {
  if (typeof (date) === 'string') {
    date = new Date(date)
  }
  console.info('date:' + date)
  var newDate = new Date(date.getFullYear(), date.getMonth() + month, date.getDate())
  return newDate
}
const addYears = function (date, year) {
  if (typeof (date) === 'string') {
    date = new Date(date)
  }
  console.info('date:' + date)
  var newDate = new Date(date.getFullYear() + year)
  return newDate
}
const setDate = function (date, year, month) {
  if (typeof (date) === 'string') {
    date = new Date(date)
  }
  console.info('date:' + date)
  var newDate = new Date(date.getFullYear() + year, month)
  return newDate
}

const getUrlParams = function (url) {
  return decodeURIComponent((new RegExp('[?|&]' + url + '=' + '([^&;]+?)(&|#|;|$)').exec(location.href) || [, ''])[1].replace(/\+/g, '%20')) || null
}

/**
 * 关键字高量
 * @param val 值(html标签)
 * @param keyword 关键字
 * @returns html标签
 */
const brightenKeyword = function (val, keyword) {
  const reg1 = new RegExp("(?<=>).+(?=<)", "g")
  if (val) {
    return val.replace(reg1, function (me) {
      return me.replace(new RegExp(keyword, "gm"), `<span style="color: red;">${keyword}</span>`)
    });
  }
}

export default {
  isKong: isKong,
  dateFormat: dateFormat,
  initDate:initDate,
  addDays: addDays,
  addMonths: addMonths,
  addYears: addYears,
  setDate: setDate,
  getUrlParams: getUrlParams,
  brightenKeyword: brightenKeyword
}
