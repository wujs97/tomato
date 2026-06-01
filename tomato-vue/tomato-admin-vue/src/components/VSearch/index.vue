<template>
  <div class="custom" @mouseenter="enterTitle" @mouseleave="leaveTitle">

    <el-collapse v-model="activeName" accordion @change="handleChange">
      <el-collapse-item name="1">
        <template slot="title">
          <div style="display: flex;just-content: center;">
            <p ref="ptitle" class="title">
              {{ headerTitle }} &nbsp;&nbsp;
            </p>
          </div>
        </template>
        <el-row v-if="displayMode=='mode1'" style="margin-bottom:-10px">
          <el-col :span="span">
            <form-create v-model="fApi" :rule="rule" :option="options" />
            <!-- 此处和和labelWidth配置一致 -->
            <div style="padding-left:90px">
              <el-button
                icon="el-icon-search"
                type="primary"
                @click="submit">搜索
              </el-button>
              <el-button style="margin-left:5px"
                         icon="el-icon-close"
                         type="primary"
                         @click="reset">重置条件
              </el-button>

              <span v-for="(option, index) in customButtonOptions" :key="index" style="margin-left:5px">
                <el-button v-if="(option.btntype||'button')=='button'"
                           :icon="option.icon"
                           :type="option.type"
                           @click="onCustomButtonClick(index)">{{ option.label }}</el-button>

                <el-dropdown v-if="option.btntype=='dropdown'"
                             split-button
                             :type="option.type"
                             @command="onCustomButtonClick">
                  <i v-if="option.icon" :class="option.icon" />{{ option.label }}
                  <el-dropdown-menu slot="dropdown">
                    <el-dropdown-item v-for="(item, i) in option.items" :key="i" :command="item.value">{{
                      item.label
                    }}</el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>
              </span>
            </div>
          </el-col>
        </el-row>

        <el-row v-if="displayMode=='mode2'" style="margin-bottom:-10px">
          <el-col :span="span">
            <form-create v-model="fApi" :rule="rule" :option="options" />

          </el-col>
          <el-col :span="24-span">
            <div style="padding-left:10px">
              <el-button
                icon="el-icon-search"
                type="primary"
                @click="submit">搜索
              </el-button>
              <el-button style="margin-left:5px"
                         icon="el-icon-close"
                         type="primary"
                         @click="reset">重置条件
              </el-button>

              <span v-for="(option, index) in customButtonOptions" :key="index" style="margin-left:5px">
                <el-button v-if="(option.btntype||'button')=='button'"
                           :icon="option.icon"
                           :type="option.type"
                           @click="onCustomButtonClick(index)">{{ option.label }}</el-button>

                <el-dropdown v-if="option.btntype=='dropdown'"
                             split-button
                             :type="option.type"
                             @command="onCustomButtonClick">
                  <i v-if="option.icon" :class="option.icon" /> {{ option.label }}
                  <el-dropdown-menu slot="dropdown">
                    <el-dropdown-item v-for="(item, i) in option.items"
                                      :key="i"
                                      :command="item.value">{{ item.label }}</el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>
              </span>

            </div>
          </el-col>
        </el-row>

      </el-collapse-item>
    </el-collapse>

  </div>
</template>

<script>
import http from "@/request/http";

export default {
  name: "VSearch",
  props: {
    span: {
      type: Number,
      require: true,
      default: 20
    },
    rule: {
      type: Array,
      require: true,
      default() {

      }
    },
    customButtonOptions: {
      type: Array,
      require: true,
      default: function () {
        return []
      }
    },
    displayMode: {
      type: String,
      require: true,
      default: "mode1"
    },
    labelWidth: {
      type: String,
      require: true,
      default: "90px"
    },
    autoSearch: {
      type: Boolean,
      require: false,
      default: false
    }
  },
  data() {
    return {
      headerTitle: "隐藏搜索栏",
      activeName: '1',
      fApi: {},
      options: {
        resetBtn: false,
        submitBtn: false,
        form: {
          labelWidth: this.labelWidth
        },
        row: {
          gutter: 0
        }
      }
    }
  },
  created() {
    if (this.rule && this.rule.length > 0) {
      const list = this.rule;
      list.forEach(item => {
        if (item.type === 'select' && item.dataurl && !(item.props && item.props.filterable && item.props.remote)) {
          http.fetchWithLoading(item.dataurl, {}).then(res => {
            item.options = res
          })
        } else if (item.type === 'TreeSelect' && item.dataurl && item.props) {
          http.fetchWithLoading(item.dataurl, {}).then(res => {
            item.props.data = res
          })
        } else if (item.type === 'cascader' && item.dataurl && item.props) {
          http.fetchWithLoading(item.dataurl, {}).then(res => {
            item.props.options = res
          })
        }
      })
      this.rule = list
    }
  },
  mounted() {
    if (this.autoSearch) {
      this.submit()
    }
  },
  methods: {
    handleChange(val) {
      if (val === "1") {
        this.headerTitle = "隐藏搜索栏"
      } else {
        this.headerTitle = "打开搜索栏"
      }
    },
    enterTitle() {
      // this.$refs.ptitle.style.display = 'block'
      // this.$refs.ptitle.style.transform = 'translateX(-5px)'
      // this.$refs.ptitle.style.transition = '2s'
    },
    leaveTitle() {
      // this.$refs.title.style.display = 'none'
    },
    onCustomButtonClick(index) {
      // console.log(this.displayMode)
      this.$emit("onCustomButtonClick", index);
    },
    submit() {
      this.fApi.submit((formData, fApi) => {
        this.onSubmitClick(formData)
      })
    },
    reset() {
      this.fApi.resetFields()
      // this.fApi.submit((formData, fApi) => {
      //   this.onSubmitClick(formData)
      // })
    },
    onSubmitClick(formData) {
      // console.log(formData)

      this.show = false
      const resultList = []
      for (let fieldname in formData) {
        const value = formData[fieldname]
        if (!value || value == "") continue
        if (value instanceof Array) {
          if (value.length == 0) continue;
        }
        const config = this.rule.find(val => {
          return val.field == fieldname;
        })
        if (config.notCondition === true) { // 不加入PageRequest条件构造，通过PageRequest的data参数直接传给后端
          continue
        }
        const type = config.type;
        if (!type) continue
        let convert_type = "string"
        // 允许自定义like
        const op = config.props.op || "="
        var convert_val = []
        if (value instanceof Array) {
          convert_val = value
        } else {
          if (op == "like") {
            convert_val = ["%" + value + "%"]
          } else {
            convert_val = [value]
          }
        }
        // 5种类型
        // string number multiple date daterange
        switch (type) {
          case "switch":
          case "input":
          case "hidden":
            convert_type = "string"
            break;
          case "InputNumber":
            convert_type = "number"
            break;
          case "autoComplete":
          case "tree":
          case "radio":
          case "checkbox":
            convert_type = "checkbox"
            break;
          case "select":
          // 级联选择器特殊处理，只取最后一级的值(配合后端查询)
          case "cascader":
            if (convert_val.length > 1) {
              convert_val = convert_val.slice(-1)
            }
            break;
          case "TreeSelect":
            convert_type = "string"
            // 自动判断多选
            if (convert_val.length > 1) {
              convert_type = "multiple"
            }
            break;
          case "DatePicker":
            // convert_type = "date"
            convert_type = config.props.type || "date"
            // if (convert_type == "datetimerange") {
            //   convert_type = "daterange"
            // }
            // if (convert_type == "monthrange") {
            //   convert_type = "monthrange"
            // }

            // if (convert_type == "datetime") {
            //   convert_type = "date"
            // }
            // if (convert_type == "month") {
            //   convert_type = "month"
            // }
            break;
          case "TimePicker":
            convert_type = "string"
            break;
          default:
            break;
        }

        fieldname = fieldname.replace("@", ".")
        resultList.push({
          type: convert_type,
          query_key: fieldname,
          op: op,
          query_value: convert_val
        })
      }
      this.$emit("searchOk", {logic_op: "and", query_list: resultList, formData: formData}); // 将formData原始参数一并返回，通过PageRequest的data参数直接传给后端
    }
  }
}
</script>

<style>
.custom .title {
  display: block;
  font-size: 14px;
}

.custom {
  margin-bottom: 10px;
}

.custom .el-collapse-item__header {
  justify-content: center;
}

.custom .el-collapse-item__header:hover {
  color: #409eff;
  background-color: #f9fafc
}

.custom .el-collapse-item__arrow {
  transform: rotate(0deg);
  margin: unset;
  width: 12px;
  height: 12px;
}

.custom .el-icon-arrow-right:before {
  content: "\E78F";
}

.custom .el-collapse-item__arrow.is-active {
  transform: rotate(-180deg);
}

</style>
