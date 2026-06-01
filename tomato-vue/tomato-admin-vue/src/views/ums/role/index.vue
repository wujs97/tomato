<template> 
  <div class="app-container">
    <v-search :rule="rule" :span="17" display-mode="mode2" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>

    <div class="table-container">
      <el-table
                ref="roleTable"
                :data="list"
                style="width: 100%;"
                border
                v-loading="listLoading">
        <el-table-column label="编号"  type="index" align="center">
        </el-table-column>
        <el-table-column label="角色" align="center">
          <template slot-scope="scope">{{scope.row.role}}</template>
        </el-table-column>
        <el-table-column label="角色名称" align="center" >
          <template slot-scope="scope">{{scope.row.roleName}}</template>
        </el-table-column>
        <el-table-column label="描述" align="center" :show-overflow-tooltip="true"  >
          <template slot-scope="scope">{{scope.row.remark}}</template>
        </el-table-column>
        <el-table-column label="用户人数"  align="center">
          <template slot-scope="scope">{{scope.row.userCount}}</template>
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
        <el-table-column label="是否启用" align="center">
          <template slot-scope="scope">
            <el-switch
              @change="handleStatusChange(scope.$index, scope.row)"
              :active-value="0"
              :inactive-value="1"
              v-model="scope.row.status">
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" align="center" width="260px">
          <template slot-scope="scope">
            <el-row>
              <el-button size="mini"
                         type="text"
                         @click="handleSelectMenu(scope.$index, scope.row)">分配菜单
              </el-button>
              <el-button size="mini"
                         type="text"
                         @click="handleSelectResource(scope.$index, scope.row)">分配资源
              </el-button>
            </el-row>
            <el-row>
              <el-button size="mini"
                         type="text"
                         @click="handleUpdate(scope.$index, scope.row)">
                编辑
              </el-button>
              <el-button size="mini"
                         type="text"
                         @click="handleDelete(scope.$index, scope.row)">删除
              </el-button>
            </el-row>
          </template>
        </el-table-column>
      </el-table>
      <pagination v-show="total>0"
                  :total="total"
                  :page.sync="listQuery.page"
                  :limit.sync="listQuery.limit"
                  @pagination="listInfo()"/>
    </div>

    <el-dialog
      :title="isEdit?'编辑角色':'添加角色'"
      :visible.sync="dialogVisible"
      width="40%">
      <el-form :model="role"
               ref="roleForm"
               label-width="150px" size="small">
        <el-form-item label="系统角色：">
          <el-input v-model="role.role" placeholder="admin" style="width: 250px"></el-input>
        </el-form-item>
        <el-form-item label="角色名称：">
          <el-input v-model="role.roleName" placeholder="系统管理员" style="width: 250px"></el-input>
        </el-form-item>
        <el-form-item label="角色描述：">
          <el-input v-model="role.remark"
                    type="textarea"
                    :rows="5"
                    style="width: 250px"></el-input>
        </el-form-item>
        <el-form-item label="是否启用：">
          <el-radio-group v-model="role.status">
            <el-radio :label="0">是</el-radio>
            <el-radio :label="1">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div align="center">
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false" size="small">取 消</el-button>
        <el-button type="primary" @click="handleDialogConfirm()" size="small">确 定</el-button>
      </span>
      </div>
    </el-dialog>
  </div>
</template>
<script>
  import {formatDate} from '@/utils/date';
  import Pagination from '@/components/Pagination'


  const defaultListQuery = {
    pageNum: 1,
    pageSize: 5,
    keyword: null
  };
  const defaultRole = {
    id: '',
    roleName: null,
    role: null,
    remark: '',
    userCount: 0,
    status: 0,
    auditAble: false
  };
  export default {
    components: {Pagination},

    name: 'roleList',
    data() {
      return {
        customButtonOptions: [
          {
            label: "添加角色",
            icon: "el-icon-plus",
            type: "success"
          },
        ],
        listQuery: {
          page: 1,
          limit: 10,
          data: {},
          queryRequest: {}
        },
        rule: [

          {
            type: "input",
            field: "role",
            title: "角色",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入角色 admin',
            },
            col: {
              span: 7
            }
          },
          {
            type: "input",
            field: "role_name",
            title: "角色名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入角色名称 管理员',
            },
            col: {
              span: 7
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
              span: 10
            }
          },
        ],
        list: null,
        total: 0,
        listLoading: false,
        dialogVisible: false,
        role: Object.assign({}, defaultRole),
        isEdit: false
      }
    },
    created() {
      this.listInfo();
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
      handleResetSearch() {
        this.listQuery = Object.assign({}, defaultListQuery);
      },
      handleSearchList() {
        this.listQuery.pageNum = 1;
        this.listInfo();
      },
      handleSizeChange(val) {
        this.listQuery.pageNum = 1;
        this.listQuery.pageSize = val;
        this.listInfo();
      },
      handleCurrentChange(val) {
        this.listQuery.pageNum = val;
        this.listInfo();
      },

      handleAdd() {
        this.dialogVisible = true;
        this.isEdit = false;
        this.role = Object.assign({}, defaultRole);
      },
      handleStatusChange(index, row) {
        this.$confirm('是否要修改该状态?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_role.save({"id": row.id, "status": row.status, "auditAble": true}).then(res => {
            this.$message({
              type: 'success',
              message: '修改成功!'
            });
            this.listInfo();
          })
        }).catch(() => {
          this.$message({
            type: 'info',
            message: '取消修改'
          });
          this.listInfo();
        });
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该角色?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_role.delete({"id": row.id}).then(res => {
            this.$message.success(res)
            this.listInfo();
          })
        });
      },
      onCustomButtonClick(index) {
        if (index === 0) {
          this.handleAdd()
        }
      },
      handleUpdate(index, row) {
        this.dialogVisible = true;
        this.isEdit = true;
        this.role = Object.assign({}, row);
      },
      handleDialogConfirm() {
        this.$confirm('是否要确认?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_role.save(this.role).then(res => {
            this.$message.success(res)
            this.dialogVisible = false;
            this.listInfo();
          })
        })
      },
      handleSelectMenu(index, row) {
        this.$router.push({path: '/ums/allocMenu', query: {roleId: row.id}})
      },
      handleSelectResource(index, row) {
        this.$router.push({path: '/ums/roleResource', query: {roleId: row.id}})
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listInfo()

      },
      listInfo() {
        this.listLoading = true;
        this.$api.admin_role.listInfo(this.listQuery).then(res => {
          this.listLoading = false;
          this.list = res.list;
          this.total = res.total;
        })

      }
    }
  }
</script>
<style></style>


