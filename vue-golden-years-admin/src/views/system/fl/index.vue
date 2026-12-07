<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" size="small" @submit.native.prevent="handleSearch">
      <el-form-item label="链接名称" prop="linkName">
        <el-input v-model="queryParams.linkName" placeholder="请输入友情链接名称" clearable />
      </el-form-item>
      <el-form-item label="状态" prop="isDelete">
        <el-select v-model="queryParams.isDelete" placeholder="链接状态" clearable>
          <el-option value="0" label="可用" />
          <el-option value="1" label="不可用" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" native-type="submit">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="refresh">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" icon="el-icon-plus" @click="handleAdd">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain size="mini" icon="el-icon-delete" :disabled="!multipleSelection.length" @click="handleDeleteBatch">删除</el-button>
      </el-col>
    </el-row>

    <el-table :data="tableData" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="序号" type="index" width="60" align="center" />
      <el-table-column label="链接名称" prop="linkName" min-width="160" show-overflow-tooltip />
      <el-table-column label="链接地址" prop="linkUrl" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" width="100" align="center">
        <template slot-scope="{ row }">
          <el-tag v-if="row.isDelete === 0" type="success">可用</el-tag>
          <el-tag v-else type="danger">不可用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" prop="createTime" width="160" align="center" />
      <el-table-column label="更新时间" prop="updateTime" width="160" align="center" />
      <el-table-column label="操作" min-width="140" align="center" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleEdit(row)">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="records > 0"
      :total="records"
      :page.sync="currentPage"
      :limit="pageSize"
      layout="total, prev, pager, next, jumper"
      @pagination="getFriendLinkList"
    />

    <el-dialog :title="title" :visible.sync="dialogFormVisible" :before-close="closeDialog" width="min(500px, calc(100vw - 32px))" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="链接名称" prop="linkName">
          <el-input v-model="form.linkName" @input="isChange = true" />
        </el-form-item>
        <el-form-item label="链接地址" prop="linkUrl">
          <el-input v-model="form.linkUrl" @input="isChange = true" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="status" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="saveEdit">确 定</el-button>
        <el-button @click="handleCancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {deleteFl, getFlList, saveOrUpdate} from "@/api/system/fl";
import {batchDelete} from "../../../api/system/fl";

export default {
  name: "fl",
  data() {
    // 校验url
    const validateUrl = (rule, value, callback) => {
      if (!value || new RegExp("^[A-Za-z]+://[A-Za-z0-9-_]+\\.[A-Za-z0-9-_%&\?\/.=]+$").test(value)) {
        callback();
      } else {
        callback(new Error("Url不合法!"));
      }
    };

    return {
      tableData: [],
      multipleSelection: [],
      dialogFormVisible: false,
      title: "添加友情链接",
      queryParams: {
        linkName: "",
        isDelete: ""
      },
      status: false,
      form: {
        // 为空则新增,不为空则修改
        id: "",
        linkName: "",
        linkUrl: "",
        isDelete: 0
      },
      // 监听表单内容是否改变
      isChange: false,
      currentPage: 1,
      pageSize: 10,
      totalPage: 0,
      records: 0,
      rules: {
        linkName: [
          {required: true, message: '链接名称不能为空', trigger: 'blur'}
        ],
        linkUrl: [
          {required: true, message: '链接地址不能为空', trigger: 'blur'},
          {validator: validateUrl}
        ],
      }
    }
  },
  created() {
    this.getFriendLinkList();
  },
  methods: {
    getFriendLinkList() {
      let params = new URLSearchParams();
      params.append("linkName", this.queryParams.linkName);
      params.append("isDelete", this.queryParams.isDelete);
      params.append("page", this.currentPage);
      params.append("pageSize", this.pageSize);
      getFlList(params).then((response) => {
        this.tableData = response.data.rows;
        this.records = response.data.records;
        this.totalPage = response.data.totalPage;
        // start 0 not 1
        this.currentPage = response.data.currentPage + 1;
      })
    },
    handleSearch() {
      this.getFriendLinkList();
    },
    handleCancel() {
      // 清除本次的校验信息
      this.$refs.form.clearValidate();
      this.dialogFormVisible = false;
      this.clearData();
    },
    // 关闭窗口
    closeDialog(done) {
      // 清除本次的校验信息
      this.$refs.form.clearValidate();
      if (this.isChange) {
        this.$confirm("是否放弃本次操作", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning"
        }).then(() => {
          this.clearStatus();
          done();
        }).catch(() => {
          /**cancel**/
        });
      } else {
        this.clearStatus();
      }
    },
    // 改变多选
    handleSelectionChange(val) {
      this.multipleSelection = val;
    },
    clearStatus() {
      this.dialogFormVisible = false;
      this.clearData();
      this.isChange = false;
    },
    handleDeleteBatch() {
      const that = this;
      if (that.multipleSelection.length <= 0) {
        that.$message.error("请先选中需要删除的内容")
        return;
      }
      this.$confirm("此操作将把选中的内容删除, 是否继续?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        let ids = [];
        for (let item of that.multipleSelection) {
          ids.push(item.id);
        }
        batchDelete(ids).then((response) => {
          this.$message.success(response.msg);
          that.multipleSelection = [];
          this.getFriendLinkList();
        })
      })
    },
    handleEdit(row) {
      this.dialogFormVisible = true;
      if (row.id !== "") {
        this.title = "编辑友情链接";
      }
      this.form.id = row.id;
      this.form.linkName = row.linkName;
      this.form.linkUrl = row.linkUrl;
    },
    saveEdit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.form.isDelete = Number(!this.status);
          saveOrUpdate(this.form).then(response => {
            this.clearStatus();
            // 添加完毕以后重新查询友情链接列表
            this.getFriendLinkList();
            this.$message.success(response.msg);
          });
        }
      });
    },
    handleAdd() {
      this.dialogFormVisible = true;
      this.title = "添加友情链接";
    },
    handleDelete(row) {
      this.$confirm("此操作将把该友情链接删除, 是否继续?", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        deleteFl(row.id).then((response) => {
          this.getFriendLinkList();
          this.$message.success(response.msg);
        })
      })
    },
    refresh() {
      this.queryParams = {
        linkName: "",
        isDelete: ""
      }
      this.getFriendLinkList();
    },
    clearData() {
      this.form = {
        id: "",
        linkName: "",
        linkUrl: "",
        isDelete: 0
      }
    }
  }
}
</script>
