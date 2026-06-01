<template>
  <div class="app-container">

    <v-search :rule="rule" :span="22" display-mode="mode1" :custom-button-options="customButtonOptions"
              @onCustomButtonClick="onCustomButtonClick" @searchOk="searchOk"/>

    <el-table ref="menuTable"
              style="width: 100%"
              :data="list"
              row-key="id"
              border
              v-loading="listLoading">
      <el-table-column label="序号" width="55" type="index" align="center">

      </el-table-column>
      <el-table-column label="菜单名称" align="center">
        <template slot-scope="scope">{{scope.row.title}}</template>
      </el-table-column>
      <el-table-column label="菜单级数" width="100" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.level==1">一级菜单</span>
          <span v-if="scope.row.level==2">二级菜单</span>
          <span v-if="scope.row.level==3">三级菜单</span>
        </template>
      </el-table-column>
      <el-table-column label="前端名称" align="center">
        <template slot-scope="scope">{{scope.row.name}}</template>
      </el-table-column>
      <!--<el-table-column label="前端图标" width="100" align="center">
        <template slot-scope="scope"><svg-icon :icon-class="scope.row.icon"></svg-icon></template>
      </el-table-column>-->
<!--      <el-table-column label="是否显示" width="100" align="center">
        <template slot-scope="scope">
          <el-switch
            @change="handleHiddenChange(scope.$index, scope.row)"
            :active-value="0"
            :inactive-value="1"
            v-model="scope.row.hidden">
          </el-switch>
        </template>
      </el-table-column>-->
      <el-table-column label="排序" width="100" align="center">
        <template slot-scope="scope">{{scope.row.orderNum }}</template>
      </el-table-column>
      <el-table-column label="创建人员" width="100" align="center">
        <template slot-scope="scope">{{scope.row.createUserName}}</template>
      </el-table-column>
      <el-table-column label="创建时间" width="155" align="center">
        <template slot-scope="scope">{{scope.row.createTime | formatDateTime}}</template>
      </el-table-column>
      <el-table-column label="修改人员" width="100" align="center">
        <template slot-scope="scope">{{scope.row.lastModifyUserName}}</template>
      </el-table-column>
      <el-table-column label="修改时间" width="155" align="center">
        <template slot-scope="scope">{{scope.row.lastModifyTime | formatDateTime}}</template>
      </el-table-column>
      <el-table-column label="设置" width="150" align="center">
        <template slot-scope="scope">

          <el-button
            size="mini"
            type="text"
            :disabled="scope.row.showPer ==1?true:false"
            @click="handleShowPerLevel(scope.$index, scope.row)">查看上级
          </el-button>
          <el-button
            size="mini"
            type="text"
            :disabled="scope.row.showNext ==1?true:false"
            @click="handleShowNextLevel(scope.$index, scope.row)">查看下级
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            @click="handleUpdate(scope.$index, scope.row)">编辑
          </el-button>
          <el-button
            size="mini"
            type="text"
            @click="handleDelete(scope.$index, scope.row)">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0"
                :total="total"
                :page.sync="listQuery.page"
                :limit.sync="listQuery.limit"
                @pagination="listInfo()"/>
  </div>


</template>

<script>
  import {fetchList, deleteMenu, updateMenu, updateHidden} from '@/api/menu'
  import {formatDate} from '@/utils/date';
  import Pagination from '@/components/Pagination'

  export default {
    components: {Pagination},
    name: "menuList",
    data() {
      return {
        list: null,
        total: 0,
        listLoading: true,
        listQuery: {
          page: 1,
          limit: 10,
          data: {
            parentId: 0,
            queryType:'list',
          },
          queryRequest: {}
        },
        rule:[

          {
            type: "input",
            field: "title",
            title: "菜单名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入菜单名称',
            },
            col: {
              span: 5
            }
          },     {
            type: "input",
            field: "name",
            title: "前端名称",
            props: {
              type: "text",
              style: "width:100%",
              op: "like",
              placeholder: '请输入前端名称',
            },
            col: {
              span: 5
            }
          },
          {
            type: "select",
            field: "level",
            title: "菜单级别",
            options: [
              {value: '1', label: '一级菜单'},
              {value: '2', label: '二级菜单'},
              {value: '3', label: '三级菜单'},
              {value: '4', label: '四级菜单'},
            ],
            props: {
              multiple: false,
              style: "width:100%"
            },
            col: {
              span: 5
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
        parentId: 0,
        customButtonOptions: [
          {
            label: "添加菜单",
            icon: "el-icon-plus",
            type: "success"
          },
        ],
      }
    },
    created() {
      this.resetParentId();
      this.listInfo();
    },
    watch: {
      $route(route) {
        this.resetParentId();
        this.listInfo();
      }
    },
    methods: {
      resetParentId() {
        this.listQuery.pageNum = 1;
        if (this.$route.query.parentId != null) {
          this.listQuery.data.parentId = this.$route.query.parentId;
          this.listQuery.data.queryType = this.$route.query.queryType;
        } else {
          this.listQuery.data.parentId = 0;
          this.listQuery.data.queryType = 'list';
        }
      },
      handleAddMenu() {
        this.$router.push('/ums/addMenu');
      },
      listInfo() {
        this.listLoading = true;
        this.$api.admin_menu.listInfo(this.listQuery).then(response => {
          this.listLoading = false;
          this.list = response.list;
          this.total = response.total;
        });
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
      handleHiddenChange(index, row) {
        updateHidden(row.id, {hidden: row.hidden}).then(response => {
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1000
          });
        });
      },
      disableNextLevel(value) {
        console.log(value)
        if (value === 1) {
          return false;
        } else {
          return true;
        }
      },
      handleShowNextLevel(index, row) {
        this.$router.push({path: '/ums/menu', query: {parentId: row.id,queryType: 'next'}})
      },
      handleShowPerLevel(index, row) {
        this.$router.push({path: '/ums/menu', query: {parentId: row.id,queryType: 'per'}})
      },
      handleUpdate(index, row) {
        this.$router.push({path: '/ums/updateMenu', query: {id: row.id}});
      },
      handleDelete(index, row) {
        this.$confirm('是否要删除该菜单', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$api.admin_menu.selectOne(row.id).then(response => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1000
            });
            this.listInfo();
          });
        });
      },
      onCustomButtonClick(index) {
        if (index === 0) {
          this.handleAddMenu()
        }
      },
      searchOk(data) {
        this.listQuery.queryRequest = data
        this.listQuery.data.parentId = 0
        this.listQuery.data.queryType = 'list'
        this.listInfo()

      },
    },
    filters: {
      formatDateTime(time) {
        if (time == null || time === '') {
          return '';
        }
        let date = new Date(time);
        return formatDate(date, 'yyyy-MM-dd hh:mm:ss')
      }


    }
  }
</script>

<style scoped>
</style>
