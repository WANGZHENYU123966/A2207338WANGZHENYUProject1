package com.example.a207338wangzhenyulab04

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@Composable
fun StoreScreen(navController: NavController) {
    // 这里拿到 ViewModel
    val vm: AppViewModel = viewModel()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val total = vm.totalCartItems()//计算购物车总数量

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.weight(1f)) {

            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())//上下滚动
            ) {

                Spacer(modifier = Modifier.height(24.dp))//留顶部空白

                Text("Store", style = MaterialTheme.typography.headlineMedium)
                Text("Healthy products and recommendations")

                Spacer(modifier = Modifier.height(16.dp))

                // =====================
                // 购物车区域
                // =====================
                Surface(
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🛒", fontSize = 20.sp)

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text("Shopping Cart")
                                Text("Items: $total", fontSize = 13.sp)//ViewModel里的数据
                            }

                            Text(
                                text = if (vm.showCart) "Hide" else "View",//展开显示Hide else
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    vm.toggleCart()//点按钮 → 调 ViewModel 方法：
                                }
                            )
                        }

                        if (vm.showCart) {//如果 showCart == true → 显示购物车内容 如果 showCart == false → 不显示

                            Spacer(modifier = Modifier.height(12.dp))

                            CartRow(
                                title = "Water Bottle",
                                count = vm.waterCount,
                                onMinus = {
                                    vm.removeWaterBottle()//数量 = vm.waterCount（来自ViewModel）
                                },
                                onPlus = {
                                    vm.addWaterBottle()//点 “-” → 调 removeWaterBottle() → 数量减1
                                  //  点 “+” → 调 addWaterBottle() → 数量加1
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            CartRow(
                                title = "Fitness Band",
                                count = vm.bandCount,
                                onMinus = {
                                    vm.removeFitnessBand()
                                },
                                onPlus = {
                                    vm.addFitnessBand()
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            CartRow(
                                title = "Calorie Notebook",
                                count = vm.notebookCount,
                                onMinus = {
                                    vm.removeNotebook()
                                },
                                onPlus = {
                                    vm.addNotebook()
                                }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
/*点击按钮
→ 调 ViewModel 的 clearCart()
→ 所有数量变 0*/
                            Button(
                                onClick = {
                                    vm.clearCart()
                                    scope.launch {/*点击按钮后
                                        → 弹出一个提示（底部小提示）
                                        → 显示：Cart cleared*/
                                        snackbarHostState.showSnackbar("Cart cleared")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Clear Cart")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // =====================
                // 分类
                // =====================
                Row(//让这一排按钮可以左右滑动
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    CategoryChip("All", vm.selectedCategory) { vm.setCategory("All") }
                    CategoryChip("Bottle", vm.selectedCategory) { vm.setCategory("Bottle") }
                    CategoryChip("Band", vm.selectedCategory) { vm.setCategory("Band") }
                    CategoryChip("Notebook", vm.selectedCategory) { vm.setCategory("Notebook") }
                }//ViewModel更新selectedCategory,UI重新组合

                Spacer(modifier = Modifier.height(18.dp))

                // =====================
                // 商品列表
                // =====================
                if (vm.selectedCategory == "All" || vm.selectedCategory == "Bottle") {
                    ProductCard(
                        image = R.drawable.water,
                        title = "Water Bottle",
                        desc = "Track water intake",
                        price = "RM 29.90",
                        count = vm.waterCount,//ViewModel 里的水瓶数量
                        onAdd = {
                            vm.addWaterBottle()//调用 ViewModel 的 addWaterBottle()
                            scope.launch {
                                snackbarHostState.showSnackbar("Added Water Bottle")
                            }
                        },
                        onMinus = {
                            vm.removeWaterBottle()//调用 ViewModel 的 removeWaterBottle()
                        }
                    )
                }

                if (vm.selectedCategory == "All" || vm.selectedCategory == "Band") {
                    ProductCard(
                        image = R.drawable.walk,
                        title = "Fitness Band",
                        desc = "Track your steps",
                        price = "RM 49.90",
                        count = vm.bandCount,
                        onAdd = {
                            vm.addFitnessBand()
                            scope.launch {
                                snackbarHostState.showSnackbar("Added Fitness Band")
                            }
                        },
                        onMinus = {
                            vm.removeFitnessBand()
                        }
                    )
                }

                if (vm.selectedCategory == "All" || vm.selectedCategory == "Notebook") {
                    ProductCard(
                        image = R.drawable.kcal,
                        title = "Calorie Notebook",
                        desc = "Track calories",
                        price = "RM 15.90",
                        count = vm.notebookCount,
                        onAdd = {
                            vm.addNotebook()
                            scope.launch {
                                snackbarHostState.showSnackbar("Added Calorie Notebook")
                            }
                        },
                        onMinus = {
                            vm.removeNotebook()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        BottomBar("store", navController)
    }
}

@Composable
fun ProductCard(
    image: Int,
    title: String,
    desc: String,
    price: String,
    count: Int,
    onAdd: () -> Unit,
    onMinus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(image),
                contentDescription = title,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 18.sp)
                Text(desc, fontSize = 13.sp)
                Text(price, color = MaterialTheme.colorScheme.primary)
                Text("In cart: $count", fontSize = 12.sp)//当前购物车数量
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(onClick = onAdd) { Text("Add") }
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = onMinus) { Text("-") }
            }
        }
    }
}
/*点击 Chip
→ onClick()
→ vm.setCategory("Bottle")
→ selectedCategory 改变
→ UI 自动刷新
→ Chip 颜色改变*/
@Composable
fun CategoryChip(
    text: String,
    selected: String,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (text == selected)
                MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun CartRow(
    title: String,
    count: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))

        Button(onClick = onMinus) { Text("-") }

        Spacer(modifier = Modifier.width(6.dp))

        Text(count.toString())

        Spacer(modifier = Modifier.width(6.dp))

        Button(onClick = onPlus) { Text("+") }
    }
}
