<template>
  <div class="app-container">
    <v-search2 :rule="rule" :span="16" display-mode="mode1" :custom-button-options="customButtonOptions" @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk" />

    <el-alert
      title="搜索条件较少的情况下，使用下方mode2样式。两种模式下的span参数均指在基础的24分栏情况下，搜索面板的span"
      type="success" />
    <v-search2 :rule="rule2" :span="12" display-mode="mode2" :custom-button-options="customButtonOptions" @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk" />
    <v-search2 :rule="rule3" :span="12" display-mode="mode2" :custom-button-options="customButtonOptions" @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk" />
    <!-- 标签超过4个字 设置 label-width 默认90px -->
    <v-search2 :rule="rule4" label-width="120px" :span="8" display-mode="mode2" :custom-button-options="customButtonOptions" @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk" />

  </div>
</template>

<script>
export default {
  name: "VSearchSample",

  data() {
    return {
      activeName: '1',
      customButtonOptions: [
      {
        label: "添加用户",
        icon: "el-icon-share",
        type: "success"
      },
      {
        label: "下拉按钮",
        btntype: "dropdown",
        icon: "el-icon-share",
        type: "success",
        items: [
          {
            value: "a",
            label: "下拉1",
            permission: []
          },
          {
            value: "b",
            label: "下拉2"
          },
          {
            value: "c",
            label: "下拉3"
          }

        ]
      },

      {
        label: "导出Excel",
        icon: "el-icon-share",
        type: "warning"
      }
      ],
      rule2: [
        {
          type: "select",
          field: "s@select_field",
          title: "下拉url",
          options: [

          ],
          dataurl: '/gps/info-school-list',
          validate: [{type: 'string', required: true, message: '请选择驾校'}],
          props: {
            multiple: false,
            style: "width:100%"
          },
          col: {
            span: 8
          }
        },
        {
          type: "DatePicker",
          field: "beg_time",
          title: "时间范围",
          value: [this.$utils.dateFormat(new Date(), 'yyyy-mm-dd') + " 00:00:00", this.$utils.dateFormat(new Date(), 'yyyy-mm-dd') + " 23:59:59"],
          defaultValue: new Date(),
          props: {
            type: "datetimerange",
            format: "yyyy-MM-dd HH:mm:ss",
            placeholder: "请选择开始时间",
            style: "width:100%"
          },
          col: {
            span: 16
          }
        }],

        rule3: [
        {
          type: "select",
          field: "carId",
          title: "远程搜索",
          options: [
            // { value: '0', label: '全部' }, { value: '越线驾驶', label: '车辆越线' }, { value: '越界驾驶', label: '车辆越界' }
          ],
          props: {
            multiple: false,
            filterable: true,
            remote: true,
            remoteMethod: this.remoteMethod,
            style: "width:100%"
          },
          col: {
            span: 8
          }
        },
        {
          type: "input",
          field: "input_field",
          title: "文本输入",
          value: '123',
          props: {
              type: "text",
              style: "width:100%",
              op: "like"
          },
          col: {
            span: 8
          }
        },
        {
          type: "DatePicker",
          field: "date_field",
          title: "单个日期",
          value: this.$utils.dateFormat(new Date(), 'yyyy-mm-dd'),
          props: {
            style: "width:100%"
          },
          col: {
            span: 8
          }
        }],
        rule4: [
        {
          type: "select",
          field: "select_field",
          title: "下拉单选",
          options: [
            { value: '0', label: '全部' }, { value: '越线驾驶', label: '车辆越线' }, { value: '越界驾驶', label: '车辆越界' }
          ],
          props: {
            multiple: false,
            style: "width:100%"
          },
          col: {
            span: 10
          }
        },
        {
          type: "input",
          field: "input_field",
          title: "多个字的长标签",
          value: '123',
          props: {
              type: "text",
              style: "width:100%",
              op: "like"
          },
          col: {
            span: 14
          }
        }],
      rule: [
        {
          type: "select",
          field: "select_field",
          title: "下拉单选",
          options: [
            { value: '0', label: '全部' }, { value: '越线驾驶', label: '车辆越线' }, { value: '越界驾驶', label: '车辆越界' }
          ],
          props: {
            multiple: false,
            style: "width:100%"
          },
          col: {
            span: 6
          }
        },
        {
          type: "input",
          field: "input_field",
          title: "文本输入",
          value: '123',
          props: {
              type: "text",
              style: "width:100%",
              op: "like"
          },
          col: {
            span: 6
          }
        },
        {
          type: "DatePicker",
          field: "beg_time",
          title: "时间范围",
          value: [this.$utils.dateFormat(new Date(), 'yyyy-mm-dd') + " 00:00:00", this.$utils.dateFormat(new Date(), 'yyyy-mm-dd') + " 23:59:59"],
          defaultValue: new Date(),
          props: {
            type: "datetimerange",
            format: "yyyy-MM-dd HH:mm:ss",
            placeholder: "请选择开始时间",
            style: "width:100%"
          },
          col: {
            span: 12
          }
        },
        {
          type: "DatePicker",
          field: "date_field",
          title: "单个日期",
          value: '',
          props: {
            style: "width:100%"
          },
          col: {
            span: 6
          }
        },
        {
          type: "InputNumber",
          field: "number_field",
          title: "数字输入",
          value: '',
          props: {
            style: "width:100%"
          },
          col: {
            span: 6
          }
        },
        {
          type: "select",
          field: "multiple_field",
          title: "下拉多选",
          options: [
            { value: '0', label: '全部' }, { value: '1', label: '车辆越线' }, { value: '2', label: '车辆越界' }
          ],
          props: {
            multiple: true,
            style: "width:100%"
          },
          col: {
            span: 6
          }
        },
        {
          type: "DatePicker",
          field: "month_field",
          title: "单个月份",
          value: '',
          props: {
            type: "month",
            placeholder: "请选择月份",
            style: "width:100%"
          },
          col: {
            span: 6
          }
        },
        {
          type: "TreeSelect",
          field: "tree_select",
          title: "下拉tree",
          value: [],
          // 远程搜索
          // dataurl: "/institutions/cons/getSchoolListTree",
          props: {
            // 自定义
            // treeOption: {
            //   lazy: false,
            //   load: null,
            //   props: {
            //     children: 'children',
            //     label: 'label',
            //     disabled: '',
            //     isLeaf: ''
            //   },
            //   key: 'id', // 获取的value字段
            //   checkStrictly: false,
            //   defaultExpandedAll: true,
            //   defaultExpandedKeys: []
            // },
            multiple: true,
            showCheckbox: true,
            data: [
              {
                id: 1,
                label: "一级 1",
                children: [
                  {
                    id: 4,
                    label: "二级 1-1",
                    children: [
                      {
                        id: 9,
                        label: "三级 1-1-1"
                      },
                      {
                        id: 10,
                        label: "三级 1-1-2"
                      }
                    ]
                  }
                ]
              },
              {
                id: 2,
                label: "一级 2",
                children: [
                  {
                    id: 5,
                    label: "二级 2-1"
                  },
                  {
                    id: 6,
                    label: "二级 2-2"
                  }
                ]
              },
              {
                id: 3,
                label: "一级 3",
                children: [
                  {
                    id: 7,
                    label: "二级 3-1"
                  },
                  {
                    id: 8,
                    label: "二级 3-2"
                  }
                ]
              }

            ]
          },
          col: {
            span: 6
          }
        },
        {
          type: "cascader",
          field: "unitId",
          title: "级联下拉",
          value: '4105000000000000000002000000',//默认值
          // 远程搜索
          dataurl: "/common/consQuery/getSchoolListTree",
          props: {
            type: "text",
            style: "width:100%",
            op: "=",
            showAllLevels: false,
            props: {
              value: 'id',
              label: 'name',
              children: 'children',
              // checkStrictly: true // 可以选择任意一级选项
            },
            options: [],
            value: ''
          },
          col: {
            span: 6
          }
        }
      ]
    }
  },
  mounted() {

  },
  methods: {
    remoteMethod: function (val) {
      if (val && val.length >= 2) {
        const _this = this;
        _this.$api.gps.info.getCarListByKeyWord({'keyWord': val}).then(res => {
          const list = this.rule3;
          list.forEach(item => {
            if (item.field == 'carId') {
              item.options = res
            }
          })
          this.rule3 = list
        });
      }
    },
    searchOk(data) {
      console.log(data)
      alert(JSON.stringify(data))
    },
    onCustomButtonClick(index) {
      alert(index)
    }
  }
}
</script>

<style>

</style>
