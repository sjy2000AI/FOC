<template>
  <div class="app-container white-background">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="系统名称" prop="systemName">
        <el-input
          v-model="queryParams.systemName"
          placeholder="请输入系统名称"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="search"  @click="handleQuery">搜索</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button icon="refresh"  @click="resetQuery">重置</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="npendingList"
              :header-cell-style="{background:'#193670',color:'#ffffff'}"
              height="500"
              border
              style="line-height:20px;"
              @selection-change="handleSelectionChange">
      <el-table-column
          min-width="60"
          align="center"
          label="序号"
          :show-overflow-tooltip="true"
      >
        <template #default="{$index}">
          <span>{{(queryParams.pageNum - 1) * queryParams.pageSize + $index + 1}}</span>
        </template>
      </el-table-column>
      <el-table-column label="系统名称" align="center" prop="systemName" >
        <template #default="scope">
          <a target="_blank" :href="scope.row.systemUrl"><u>{{scope.row.systemName}}</u></a>
        </template>
      </el-table-column>
      <el-table-column label="代办数量" align="center" prop="pendingNum" />
      <el-table-column label="备注" align="center" prop="remark" />
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改其他作业代办对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="form.userId" placeholder="请输入用户ID" />
        </el-form-item>
        <el-form-item label="系统名称" prop="systemName">
          <el-input v-model="form.systemName" placeholder="请输入系统名称" />
        </el-form-item>
        <el-form-item label="代办数量" prop="pendingNum">
          <el-input v-model="form.pendingNum" placeholder="请输入代办数量" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listNpending, getNpending, delNpending, addNpending, updateNpending } from "@//api/work/npending";

export default {
  name: "Npending",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 其他作业代办表格数据
      npendingList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        userId: null,
        systemName: null,
        pendingNum: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        systemName: [
          { required: true, message: "系统名称不能为空", trigger: "blur" }
        ],
        pendingNum: [
          { required: true, message: "代办数量不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询其他作业代办列表 */
    getList() {
      this.loading = true;
      listNpending(this.queryParams).then(response => {
        this.npendingList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        userId: null,
        systemcode: null,
        systemName: null,
        pendingNum: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        isDeleted: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加其他作业代办";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getNpending(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改其他作业代办";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateNpending(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addNpending(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除其他作业代办编号为"' + ids + '"的数据项？').then(function() {
        return delNpending(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('work/npending/export', {
        ...this.queryParams
      }, `npending_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
<style lang='scss' scoped>
.common-card{
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.common-card-form{
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  padding: 10px 10px 0px 10px !important;
}
.drawer-title{
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.tip-text{
  font-size: small;
  color: #418ab3;
}
.tool-item{
  margin-left: 12px;
}
.checkbox_overflow{
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
  .checkbox_item{
    margin-left: 10px;
  }
}
.common-width{
  width: 180px;
}
.white-background{
  background-color: #FFFFFF;
}
</style>