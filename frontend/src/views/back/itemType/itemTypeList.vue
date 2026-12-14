<template>
  <div>
    <!--    搜索框-->
    <center>
      <el-form :inline="true" :model="pageData" class="demo-form-inline">
        <el-form-item label="搜索商品类别">
          <el-input v-model="pageData.param" placeholder="请输入查询商品类别"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="selectItemType" icon="el-icon-search"></el-button>
        </el-form-item>
      </el-form>
    </center>
    <!--    新增商品按钮-->
    <el-button type="primary" @click="dialogFormVisibleAdd = true">新增商品类别</el-button>
    <!--    表格-->
    <el-table
      :data="tableData"
      stripe
      style="width: 100%">
      <!--      获取序号-->
      <el-table-column
        type="index"
        label="序号"
        width="200"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="itemTypeId"
        label="ID"
        width="200"
        align="center"
      >
      </el-table-column>
      <el-table-column
        prop="itemTypeName"
        label="商品类别名"
        width="600"
        align="center"
      >
      </el-table-column>
      <el-table-column
        label="操作"
        align="right">
        <template slot-scope="scope">
          <el-button @click="deleteItemType(scope.row.itemTypeId, scope.row.itemTypeName)" type="danger" size="small" icon="el-icon-delete"></el-button>
          <el-button  @click="openUpdateWindow(scope.row.itemTypeId, scope.row.itemTypeName)" type="primary" size="small" icon="el-icon-edit" ></el-button>
        </template>
      </el-table-column>

    </el-table>
    <center>
      <div class="block">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageData.page"
          :page-sizes="[3, 5, 8]"
          :page-size="pageData.size"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total">
        </el-pagination>
      </div>
    </center>

    <!--    修改弹窗-->
    <el-dialog title="修改商品类别" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updateItemType">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updateItemType.itemTypeId" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="商品类别名" :label-width="formLabelWidth">
          <el-input v-model="updateItemType.itemTypeName" autocomplete="off" ></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
          <el-button type="primary" @click="updateTheItemType">确 定</el-button>
        </div>
      </center>
    </el-dialog>

    <!--    新增商品-->
    <!--    新增弹窗-->
    <el-dialog title="新增商品类别" :visible.sync="dialogFormVisibleAdd">
      <el-form :model="addItemType">
        <el-form-item label="商品类别名" :label-width="formLabelWidth">
          <el-input v-model="addItemType.itemTypeName" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <center>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
          <el-button type="primary" @click="addTheItemType">确 定</el-button>
        </div>
      </center>

    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      tableData: [],
      pageData: {
        page: 1,
        size: 5,
        param: null
      },
      total: 0,
      updateItemType: {
        itemTypeId: 0,
        itemTypeName: null
      },
      dialogFormVisibleUpdate: false,
      dialogFormVisibleAdd: false,
      addItemType: {
        itemTypeName: null
      },
      formLabelWidth: '120px'
    }
  },
  methods: {
    loadTableData() {
      let _this = this
      _this.$axios({
        url: 'itemType/findItemTypes',
        method: 'get',
        params: _this.pageData
      }).then(res => {
        _this.tableData = res.data.data.records
        _this.total = res.data.data.total
      }).catch(error => {
        console.log(error)
        _this.$message.error('获取数据失败')
      })
    },
    deleteItemType(itemTypeId, itemTypeName) {
      let _this = this;
      _this.$confirm("此操作将删除" + itemTypeName + "是否继续?", '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        _this.$axios({
          url: 'itemType/deleteItemType/' + itemTypeId,
          method: 'delete'
        }).then(res => {
          if (res.data.status === 200) {
            _this.$message.success(res.data.msg)
            setTimeout(() => {
              _this.loadTableData()
            }, 500)
          } else {
            _this.$message.error(res.data.msg)
          }
        })
      }).catch(error => {
        console.log(error)
        _this.$message.error('delete itemType error');
      }).catch(() => {
          _this.loadTableData();
        }
      );
    },
    openUpdateWindow(itemTypeId, itemTypeName) {
      this.updateItemType = {
        itemTypeId: itemTypeId,
        itemTypeName: itemTypeName
      }

      this.dialogFormVisibleUpdate = true
    },
    updateTheItemType() {
      let _this = this
      let updateData = _this.updateItemType
      _this.$axios({
        url: 'itemType/updateItemType',
        method: 'put',
        data: JSON.stringify(updateData)
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          _this.dialogFormVisibleUpdate = false
          setTimeout(() => {
            _this.dialogFormVisibleUpdate = false
            _this.loadTableData()
          }, 500)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('update itemType error')
      })
    },
    addTheItemType() {
      let _this = this
      let addData = _this.addItemType
      _this.$axios({
        url: 'itemType/addItemType',
        method: 'post',
        data: JSON.stringify(addData)
      }).then(res => {
        if (res.data.status === 200) {
          _this.$message.success(res.data.msg)
          _this.dialogFormVisibleAdd = false
          setTimeout(() => {
            _this.dialogFormVisibleAdd = false
            _this.loadTableData()
          }, 500)
        } else {
          _this.$message.error(res.data.msg)
        }
      }).catch(error => {
        console.log(error)
        _this.$message.error('add itemType error')
      })
    },
    handleSizeChange(val) {
      this.pageData.size = val;
      this.loadTableData();
    },
    handleCurrentChange(val) {
      this.pageData.page = val;
      this.loadTableData();
    },
    selectItemType() {
      this.pageData.page = 1
      this.loadTableData()
    },
  },

  created() {
    this.loadTableData()
  }
}
</script>

<style scoped>

</style>
