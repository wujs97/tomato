<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="20" display-mode="mode1" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>
    <div class="table-container">
      <el-table ref="resourceTable"
                :data="list"
                style="width: 100%;"
                :show-overflow-tooltip="true"
                border
                v-loading="listLoading">
        <el-table-column
          type="selection"
          width="55">
        </el-table-column>
        <el-table-column label="序号" width="55" type="index" align="center">

        </el-table-column>
        <el-table-column label="接口类型"  align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.type==1" style="color: #67C23A">通用接口</span>
            <span v-if="scope.row.type==2" style="color: #1478F0">需要登录</span>
            <span v-if="scope.row.type==3" style="color: red">权限验证</span>
          </template>
        </el-table-column>
        <el-table-column label="接口名称" :show-overflow-tooltip="true" align="center">
          <template slot-scope="scope">{{scope.row.name}}</template>
        </el-table-column>
        <el-table-column label="接口路径" :show-overflow-tooltip="true" align="center">
          <template slot-scope="scope">{{scope.row.interfaceUrl}}</template>
        </el-table-column>
        <el-table-column label="接口描述" :show-overflow-tooltip="true"  align="center">
          <template slot-scope="scope">{{scope.row.description}}</template>
        </el-table-column>
        <el-table-column label="创建人员"  align="center">
          <template slot-scope="scope">{{scope.row.createUserName}}</template>
        </el-table-column>
        <el-table-column label="创建时间"  align="center">
          <template slot-scope="scope">{{scope.row.createTime | formatDateTime}}</template>
        </el-table-column>
        <el-table-column label="修改人员"  align="center">
          <template slot-scope="scope">{{scope.row.lastModifyUserName}}</template>
        </el-table-column>
        <el-table-column label="修改时间"  align="center">
          <template slot-scope="scope">{{scope.row.lastModifyTime | formatDateTime}}</template>
        </el-table-column>
        <el-table-column label="接口状态" align="center" >
          <template slot-scope="scope">
            <span v-if="scope.row.status == 1" style="color: red">
              已禁用
            </span>
            <span v-else style="color: #1478F0">已启用</span>
          </template>
        </el-table-column>
        <el-table-column label="操作"  fixed="right" align="center">
          <template slot-scope="scope">
            <el-button size="mini"
                       type="text"
                       @click="handleUpdate(scope.$index, scope.row)">编辑
            </el-button>
            <el-button size="mini"
                       type="text"
                       @click="handleDelete(scope.$index, scope.row)">删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <pagination v-show="total>0"
                :total="total"
                :page.sync="listQuery.page"
                :limit.sync="listQuery.limit"
                @pagination="listInfo()"/>
    <el-dialog
      :title="isEdit?'编辑接口':'添加接口'"
      :visible.sync="dialogVisible"
      @close="closeForm()"
      width="40%">
      <el-form :model="resource"
               ref="resource"
               :rules="resourceFormRules"
               label-width="150px" size="small">
        <el-form-item label="接口类型：" prop="type">
          <el-radio-group v-model="resource.type">
            <el-radio border size="medium" style="width: 100px" :label="1">通用接口</el-radio>
            <el-radio border size="medium" style="width: 100px" :label="2">需要登录</el-radio>
            <el-radio border size="medium" style="width: 100px" :label="3">权限验证</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="接口分类：" v-show="resource.type==3">
          <div class="block">
            <el-cascader
              placeholder="试试搜索：用户模块"
              :options="options"
              :props="{    label: 'name', value: 'id', children: 'children', multiple: true,checkStrictly: true}"
              v-model="resource.categoryIdList"
              filterable
              clearable></el-cascader>
          </div>
        </el-form-item>
        <el-form-item label="接口名称：" prop="name">
          <el-input v-model="resource.name" style="width: 250px"></el-input>
        </el-form-item>
        <el-form-item label="接口路径： " prop="interfaceUrl">
          <el-input v-model="resource.interfaceUrl" style="width: 250px"></el-input>
        </el-form-item>

        <el-form-item label="接口描述：" prop="description">
          <el-input v-model="resource.description"
                    type="textarea"
                    :rows="5"
                    style="width: 250px"></el-input>
        </el-form-item>
        <el-form-item label="接口状态：" prop="status">
          <el-radio-group v-model="resource.status">
            <el-radio border size="medium" style="width: 135px" :label="0">启用</el-radio>
            <el-radio border size="medium" style="width: 135px" :label="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

      </el-form>
      <div slot="footer" class="dialog-footer" style="text-align: center ">
        <el-button type="primary" @click="handleDialogConfirm('resource')" size="small">确 定</el-button>
        <el-button @click="dialogVisible = false" size="small">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>

  import {formatDate} from '@/utils/date';
  import Pagination from '@/components/Pagination'

  const defaultListQuery = {
    pageNum: 1,
    pageSize: 10,
    nameKeyword: null,
    urlKeyword: null,
    categoryId: null
  };
  const defaultResource = {
    id: '',
    name: '',
    interfaceUrl: '',
    categoryId: '',
    description: '',
    status: '0',
    type: '1',
    categoryIdList: '',
  };
  export default {
    components: {Pagination},

    name: 'resourceList',
    data() {
      return {
        selectedOptions: [[2, 4]],
        defaultParams: {
          label: "name",
          value: "id",
          children: "children",
          multiple: true,
          checkStrictly: true
        },
        listQuery: {
          page: 1,
          limit: 10,
          data: {},
          queryRequest: {}
        },
        listCategoryQuery: {
          page: 1,
          limit: 10,
          data: {
            "type": "show_max_no"
          },
          queryRequest: {}
        },
        customButtonOptions: [
          {
            label: "添加接口",
            icon: "el-icon-plus",
            type: "success"
          },
        ],
        options: [],
        list: null,
        total: 0,
        listLoading: false,
        dialogVisible: false,
        resource: {
          id: '',
          name: '',
          interfaceUrl: '',
          categoryId: '',
          description: '',
          status: 0,
          type: 1,
          categoryIdList: '',
        },
        isEdit: false,
        categoryOptions: [],
        defaultCategoryId: null,
        rule: [
          {
            type: "select",
            field: "type",
            title: "接口类型",
            options: [
              {value: '', label: '全部'}, {value: '1', label: '通用接口'}, {value: '2', label: '需要登录'}, {value: '3', label: '权限验证'},
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 6
            }
          }, {
            type: "select",
            field: "status",
            title: "接口状态",
            options: [
              {value: '', label: '全部'}, {value: '0', label: '启用'}, {value: '1', label: '禁用'},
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
            field: "name",
            title: "接口名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入接口名称',
            },
            col: {
              span: 6
            }
          }, {
            type: "input",
            field: "interface_url",
            title: "接口路径",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入接口路径url',
            },
            col: {
              span: 6
            }
          },
          {
            type: "DatePicker",
            field: "create_time",
            title: "创建时间",
            value: [],
            props: {
              type: "datetimerange",
              format: "yyyy-MM-dd HH:mm:ss",
              placeholder: "请选择开始时间",
              style: "width:100%"
            },
            col: {
              span: 9
            }
          },

        ],
        resourceFormRules: {
          name: [
            {required: true, message: '请输入接口名称', trigger: 'blur'}
          ],
          description: [
            {required: true, message: '请选择接口类型', trigger: 'blur'}
          ],
          status: [
            {required: true, message: '请选择接口状态', trigger: 'blur'}
          ],
          type: [
            {required: true, message: '请输入接口路径', trigger: 'blur'}
          ],
          interfaceUrl: [
            {required: true, message: '请输入接口路径', trigger: 'blur'}
          ],
        },
      }
    },
    created() {
      this.listInfo();
      this.getCateList();
    },
    filters: {
      formatDateTime(time) {
        if (time == null || time === '') {
          return '';
        }
        let date = new Date(time);
        return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
      }
    },
    methods: {
      closeForm() {
        this.resource.id = '',
          this.resource.name = '',
          this.resource.interfaceUrl = '',
          this.resource.categoryId = '',
          this.resource.description = '',
          this.resource.status = 0,
          this.resource.type = 1,
          this.resource.categoryIdList = ''
      },
      handleAdd() {
        this.dialogVisible = true;
        this.isEdit = false;
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该接口?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_resource.deleteInterface({"id": row.id}).then(res => {
            this.$message.success(res)
            this.listInfo();
          });
        });
      },
      handleUpdate(index, row) {
        this.dialogVisible = true;
        this.isEdit = true;
        this.resource = Object.assign({}, row);
        console.log(window.JSON.stringify(this.resource))
      },
      handleDialogConfirm: function (formName) {
        if (this.resource.type === 3 && this.resource.categoryIdList === "") {
          this.$message({
            message: '请选择接口所属分类',
            type: 'warning'
          });
          return
        }

        this.$refs[formName].validate((valid) => {
          if (valid) {
            this.$confirm('是否要确认?', '提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning'
            }).then(() => {
              this.listLoading = true;
              this.$api.admin_resource.interfaceSaveOrUpdate(this.resource).then(res => {
                this.listLoading = false;
                this.$message.success(res)
                this.dialogVisible = false
                this.closeForm()
                this.listInfo()
                this.getCateList()
              })

            })
          } else {
            console.log('error submit!!');
            return false;
          }
        })
      },

      listInfo() {
        this.listLoading = true;
        this.$api.admin_resource.listInfo(this.listQuery).then(res => {
          this.listLoading = false;
          this.total = res.total
          this.list = res.list
        })
      },
      getCateList() {
        this.$api.admin_resource.categoryListInfo(this.listCategoryQuery).then(res => {
          this.options = res
        })
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listQuery.data.queryType = 'list'
        this.listInfo()

      },
      onCustomButtonClick(index) {
        if (index === 0) {
          this.handleAdd()
        }
      },

    }
  }
</script>
<style lang="css">
  .el-tooltip__popper {

    font-size: 14px;

    max-width: 50%;

    backgroud: #68859a !important; /*背景色　　!important优先级*/

  }

  /*设置显示隐藏部分内容，按50%显示*/

</style>


