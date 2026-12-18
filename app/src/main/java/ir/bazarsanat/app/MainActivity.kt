package ir.bazarsanat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*

data class Category(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
data class Listing(val title: String, val company: String, val city: String, val price: String, val category: String)

private val categories = listOf(
    Category("محصولات تولیدی", Icons.Default.Inventory2),
    Category("مواد اولیه", Icons.Default.Science),
    Category("ماشین‌آلات", Icons.Default.PrecisionManufacturing),
    Category("استخدام صنعتی", Icons.Default.Groups),
    Category("خدمات صنعتی", Icons.Default.Handyman),
    Category("مشارکت صنعتی", Icons.Default.Handshake)
)
private val sampleListings = listOf(
    Listing("ورق فولادی گالوانیزه", "فولاد گستر پارس", "اصفهان", "تماس برای قیمت", "مواد اولیه"),
    Listing("دستگاه CNC سه محور", "ماشین‌سازی نوین", "تهران", "۲٬۸۰۰٬۰۰۰٬۰۰۰ تومان", "ماشین‌آلات"),
    Listing("قطعات تزریق پلاستیک", "پارس پلیمر", "قزوین", "استعلام قیمت", "محصولات تولیدی"),
    Listing("نیازمند تکنسین برق صنعتی", "صنایع دقیق آریا", "تبریز", "حقوق توافقی", "استخدام صنعتی")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BazarSanatApp() }
    }
}

@Composable
fun BazarSanatApp() {
    val nav = rememberNavController()
    var selected by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF155E75), secondary = androidx.compose.ui.graphics.Color(0xFFF59E0B))) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val items = listOf("خانه", "جستجو", "ثبت آگهی", "حساب من")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Search, Icons.Default.AddCircle, Icons.Default.Person)
                    items.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = {
                                selected = index
                                when(index) { 0 -> nav.navigate("home"); 1 -> nav.navigate("search"); 2 -> nav.navigate("post"); 3 -> nav.navigate("account") }
                            },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding)) {
                composable("home") { HomeScreen(onCategory = { nav.navigate("search") }) }
                composable("search") { SearchScreen() }
                composable("post") { PostScreen() }
                composable("account") { AccountScreen() }
            }
        }
    }
}

@Composable
fun HomeScreen(onCategory: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(18.dp))
            Text("بازار صنعت ایران", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("بازار تخصصی خرید، فروش و تأمین صنعت", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = "", onValueChange = {}, readOnly = true, placeholder = { Text("جستجوی کالا، مواد اولیه، دستگاه یا شغل") }, leadingIcon = { Icon(Icons.Default.Search, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            Spacer(Modifier.height(20.dp))
            Text("دسته‌بندی‌ها", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
        }
        items(categories.chunked(2)) { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { category ->
                    Card(onClick = { onCategory(category.title) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(category.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(category.title, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(12.dp))
            Text("آگهی‌های تازه", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
        }
        items(sampleListings) { ListingCard(it) }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun ListingCard(item: Listing) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text("${item.company}  •  ${item.city}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.category, color = MaterialTheme.colorScheme.primary)
                Text(item.price, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun SearchScreen() {
    var query by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("همه شهرها") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("جستجوی آگهی‌های صنعتی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("عنوان کالا، شرکت یا نیازمندی") }, leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(city, { city = it }, modifier = Modifier.fillMaxWidth(), label = { Text("استان / شهر") })
        Spacer(Modifier.height(16.dp))
        val filtered = sampleListings.filter { it.title.contains(query, true) || it.company.contains(query, true) || query.isBlank() }
        LazyColumn { items(filtered) { ListingCard(it) } }
    }
}

@Composable
fun PostScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(14.dp))
        Text("ثبت آگهی ویژه واحدهای صنعتی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("برای انتشار آگهی، ابتدا باید هویت واحد تولیدی یا صنعتی شما توسط مدیریت بازار صنعت ایران تأیید شود.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        Button(onClick = {}, enabled = false) { Text("ثبت آگهی پس از تأیید حساب") }
        Text("وضعیت نمونه حساب: تأیید نشده", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun AccountScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("حساب کاربری", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        ListItem(leadingContent = { Icon(Icons.Default.Factory, null) }, headlineContent = { Text("پروفایل واحد صنعتی") }, supportingContent = { Text("ثبت اطلاعات کارخانه و مدارک هویتی") })
        ListItem(leadingContent = { Icon(Icons.Default.Verified, null) }, headlineContent = { Text("وضعیت احراز هویت") }, supportingContent = { Text("در انتظار ثبت و بررسی مدارک") })
        ListItem(leadingContent = { Icon(Icons.Default.ListAlt, null) }, headlineContent = { Text("آگهی‌های من") }, supportingContent = { Text("مدیریت، ویرایش و تمدید آگهی‌ها") })
        ListItem(leadingContent = { Icon(Icons.Default.FavoriteBorder, null) }, headlineContent = { Text("علاقه‌مندی‌ها") })
        ListItem(leadingContent = { Icon(Icons.Default.SupportAgent, null) }, headlineContent = { Text("پشتیبانی") })
    }
}
