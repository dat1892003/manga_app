package com.example.manga_app

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.manga_app.Model.fetchdata
import com.example.manga_app.HomePage_Data_Class.DataTruyen
import com.example.manga_app.ImageChapter_Data.ChapterImage
import com.example.manga_app.ImageChapter_Data.Item
import com.example.manga_app.List_Manga_Type_Data_Class.Items
import com.example.manga_app.List_Manga_Type_Data_Class.Respone
import com.example.manga_app.MangaDetails_Data.ServerData
import com.example.manga_app.ui.theme.Manga_appTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Manga_appTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val uiController =  rememberSystemUiController()
                    SideEffect {
                        uiController.isStatusBarVisible = false
                        uiController.setSystemBarsColor(
                            color = Color.White
                        )
                    }
                    NavHost(navController = navController, startDestination = "home"){
                        composable("home") { HomePage(controller = navController) }
                        composable("details/{slug}") {
                            content ->
                            val slug = content.arguments?.getString("slug") ?: ""
                            DetailsPage(slug,{},{})
                        }
                        composable("read/{slug}") {
                                content ->
                            val slug = content.arguments?.getString("slug") ?: ""
                            DetailsPage(slug,{},{})
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun HomePage(controller : NavController) {
    var response by remember { mutableStateOf<DataTruyen?>(null) }
    var page by remember { mutableIntStateOf(1) }
    var listRespone by remember { mutableStateOf<Respone?>(null) }
    var searchText by remember{ mutableStateOf("") }
    var searchQuery by remember{ mutableStateOf("") }
    var type by remember { mutableStateOf<Items?>(null) }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var currentPage by remember { mutableStateOf(0) }
    var slug by remember { mutableStateOf("") }
    var listServerData  by remember { mutableStateOf<List<ServerData>>(emptyList()) }
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val data = fetchdata().getJsonFromApi("https://otruyenapi.com/v1/api/the-loai")
                val gson = Gson()
                val parsed = gson.fromJson(data, Respone::class.java)
                withContext(Dispatchers.Main) {
                    listRespone = parsed
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    println("Lỗi ${e.message}")
                }
            }
        }
    }

    LaunchedEffect(page, type, searchQuery) {
        withContext(Dispatchers.IO) {
            try {
                val url = when {
                    searchQuery.isNotBlank() ->
                        "https://otruyenapi.com/v1/api/tim-kiem?keyword=$searchQuery&page=$page"
                    type != null ->
                        "https://otruyenapi.com/v1/api/the-loai/${type?.slug}?page=$page"
                    else ->
                        "https://otruyenapi.com/v1/api/danh-sach/truyen-moi?page=$page"
                }

                val data = fetchdata().getJsonFromApi(url)
                val gson = Gson()
                val parsed = gson.fromJson(data, DataTruyen::class.java)
                withContext(Dispatchers.Main) {
                    response = parsed
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    println("Lỗi ${e.message}")
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
                ModalDrawerSheet(modifier = Modifier.width(200.dp)) {
                    Text(
                        text = "Danh sách truyện",
                        modifier = Modifier.padding(16.dp)
                    )
                    Divider()
                    val itemsList = listRespone?.data?.items ?: emptyList()
                    LazyColumn {
                        items(itemsList) {
                            item ->Text(
                            text = item.name ?: "Lỗi",
                            style = TextStyle(color = if (type?.Id == item.Id) Color.Red else Color.Black),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    type = item
                                    page = 1
                                    slug = ""
                                    scope.launch {
                                        drawerState.close()
                                    }
                                }
                                .padding(16.dp)
                        )
                        }
                    }
                }

        }
    ) {
        Scaffold(topBar = {
            HeadBar(drawerState, scope, searchText, onsearchChange = {searchText=it}, onsearchActions = {page=1; type =null; searchQuery = searchText}, onhomeClick = {controller.navigate("home")} ) }) { innerPadding ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.padding(innerPadding)
            ) {
                if(listServerData.isNotEmpty()){
                    ReaderScreen(chapters = listServerData, currentPage,{new -> currentPage = new})
                }else if (slug!=""){
                    DetailsPage(slug = slug, {new -> currentPage = new}, {new-> listServerData = new})
                } else
                    gridview(gridState, response, searchQuery, page, scope, {new->page= new},{new->slug=new})
            }

        }
    }

}


@Composable
private fun gridview(
    gridState: LazyGridState,
    response: DataTruyen?,
    searchQuery: String,
    page: Int,
    scope: CoroutineScope,
    onPageChange: (Int) -> Unit,
    onClick: (String) ->Unit,
) {
    Column {
        Surface(
            color = MaterialTheme.colorScheme.background, modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    state = gridState
                ) {
                    val images = response?.data?.seoOnPage?.ogImage ?: emptyList()
                    items(images.size) { index ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(color = Color.Gray)
                                .clickable {
                                    if (response?.data?.items?.get(index)?.slug != null) {
                                        onClick(response?.data?.items?.get(index)?.slug!!)
                                    }
                                },
                        ) {
                            val url = when {
                                searchQuery.isNotBlank() -> "${response?.data?.APPDOMAINCDNIMAGE}/uploads/${
                                    response?.data?.seoOnPage?.ogImage?.get(index)
                                }"

                                else -> "${response?.data?.APPDOMAINCDNIMAGE}${
                                    response?.data?.seoOnPage?.ogImage?.get(
                                        index
                                    )
                                }"
                            }
                            SubcomposeAsyncImage(
                                model = "$url",
                                contentDescription = "Ảnh",
                                modifier = Modifier.size(120.dp),
                                contentScale = ContentScale.Crop,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(32.dp),
                                            strokeWidth = 3.dp
                                        )
                                    }
                                },
                                error = {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Lỗi tải ảnh",
                                        modifier = Modifier.size(32.dp),
                                        tint = Color.Red
                                    )
                                }
                            )
                            Text(
                                text = "${response?.data?.items?.get(index)?.name}",
                                style = TextStyle(
                                    textAlign = TextAlign.Center,
                                    color = Color.White,
                                ),
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.5f)) // nền mờ để dễ đọc chữ
                                    .padding(4.dp)
                                    .align(Alignment.BottomCenter),

                                )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            onPageChange(page - 1)
                            scope.launch { gridState.animateScrollToItem(0) }
                        },
                        enabled = page > 1
                    ) {
                        Text("Trước")
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            onPageChange(page + 1)
                            scope.launch { gridState.animateScrollToItem(0) }
                        },
                        enabled = page < (response?.data?.params?.pagination?.pageRanges ?: 0)
                    ) {
                        Text("Sau")
                    }
                }
            }
        }
    }
}

@Composable
fun DetailsPage(slug:String?, currentPageChange: (Int) -> Unit, onSelectChapter:(List<ServerData>)->Unit) {
    val url = "https://otruyenapi.com/v1/api/truyen-tranh/"
    var response by remember{ mutableStateOf<com.example.manga_app.MangaDetails_Data.Respone?>(null) }
    val categories = response?.data?.item?.category?.joinToString(","){ it.name!! }
    LaunchedEffect(slug) {
        withContext(Dispatchers.IO) {
            try {
                val data = fetchdata().getJsonFromApi("$url$slug")
                val gson = Gson()
                val parsed = gson.fromJson(data, com.example.manga_app.MangaDetails_Data.Respone::class.java)
                withContext(Dispatchers.Main) {
                    response = parsed
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    println("Lỗi ${e.message}")
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hình ảnh
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.LightGray),
                ) {
                    SubcomposeAsyncImage(
                        model = "${response?.data?.seoOnPage?.seoSchema?.image}",
                        contentDescription = "Ảnh",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 3.dp,
                                    color = Color.White
                                )
                            }
                        })
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Text: Tên truyện
                Text(
                    text = response?.data?.item?.name ?:"Đang tải truyện",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )

                // Text: Thể loại
                Text(
                        text = "Thể loại:${categories?:"Đang tải"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp), // thêm padding cho đẹp
                    horizontalArrangement = Arrangement.Center, // căn giữa
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val chapters = response?.data?.item?.chapters?.get(0)?.serverData ?: emptyList()
                            onSelectChapter(chapters)
                            currentPageChange(0)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor =  Color.Green, contentColor = Color.Black)
                    ) {
                        Text("Đọc từ đầu", style = TextStyle(color = Color.Black))
                    }

                    Spacer(modifier = Modifier.width(12.dp)) // khoảng cách giữa 2 nút

                    Button(
                        onClick = {
                            val chapters = response?.data?.item?.chapters?.get(0)?.serverData ?: emptyList()
                            onSelectChapter(chapters)
                            currentPageChange(chapters.size-1)
                        },
                        colors = ButtonDefaults.buttonColors(Color.Red)
                    ) {
                        Text("Đọc mới nhất")
                    }
                }
                Divider()
                // Danh sách chapter cuộn với kích thước cố định
                Box(
                    modifier = Modifier
                        .fillMaxWidth() // kích thước cố định
                ) {
                    LazyColumn {
                        val chapters = response?.data?.item?.chapters?.get(0)?.serverData ?: emptyList()
                        items(chapters.size) { index ->
                            Text(
                                text = "Chapter ${chapters.get(index).chapterName}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .clickable {
                                        currentPageChange(index)
                                        onSelectChapter(chapters)
                                    }
                            )
                            Divider()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeadBar(state : DrawerState, scope : CoroutineScope, searchText : String, onsearchChange: (String)-> Unit, onsearchActions: () -> Unit, onhomeClick: ()->Unit){
    Surface(color = MaterialTheme.colorScheme.background) {
        TopAppBar(
            title = { Text(text = "Truyện Tranh", modifier = Modifier.clickable { onhomeClick() }) },
            navigationIcon = {
                IconButton(onClick = {
                    scope.launch {
                        state.open()
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "List"
                    )
                }
            },
            actions = {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = onsearchChange ,
                    placeholder = { Text(text = "Tìm kiếm") },
                    singleLine = true,
                    modifier = Modifier
                        .width(150.dp)
                        .padding(end = 5.dp),
                    shape = RoundedCornerShape(20.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = Color.Black),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onsearchActions()
                    })
                )
                IconButton(onClick = { onsearchActions() }) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                }
            }
        )
    }
}

@Preview(showBackground = true,
    showSystemUi = true,
    device =  Devices.PIXEL_4,
    )

@Composable
fun GreetingPreview() {
    Manga_appTheme {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "home"){
            composable("home") { HomePage(controller = navController) }
        }
        HomePage(controller = navController)
    }
}

@Composable
fun ReaderScreen(
    chapters: List<ServerData>,          // Danh sách chapter
    currentChapterIndex: Int,        // Chapter đang xem
    onChapterChange: (Int) -> Unit,
) {
    val scrollState = rememberLazyListState()
    var response by remember { mutableStateOf<com.example.manga_app.ImageChapter_Data.Respone?>(null) }
    var isBottomBarVisible by remember { mutableStateOf(true) }
    LaunchedEffect(currentChapterIndex) {
        scrollState.scrollToItem(0)
    }
    LaunchedEffect(scrollState) {
        var previousOffset = 0
        snapshotFlow { scrollState.firstVisibleItemScrollOffset }
            .collect { offset ->
                if (offset > previousOffset) {
                    isBottomBarVisible = false // cuộn xuống -> ẩn
                } else if (offset < previousOffset) {
                    isBottomBarVisible = true  // cuộn lên -> hiện
                }
                previousOffset = offset
            }
    }
    LaunchedEffect(currentChapterIndex) {
        withContext(Dispatchers.IO) {
            try {
                val data = fetchdata().getJsonFromApi(chapters?.get(currentChapterIndex)?.chapterApiData!!)
                val gson = Gson()
                val parsed = gson.fromJson(data, com.example.manga_app.ImageChapter_Data.Respone::class.java)
                withContext(Dispatchers.Main) {
                    response = parsed
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    println("Lỗi ${e.message}")
                }
            }
        }
    }


    Scaffold(
        bottomBar = {
            AnimatedVisibility(visible = isBottomBarVisible,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })) {
                BottomAppBar(modifier = Modifier.height(40.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center, // ✅ căn giữa
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Nút prev
                        IconButton(
                            onClick = {
                                if (currentChapterIndex > 0) {
                                    onChapterChange(currentChapterIndex - 1)
                                }
                            },
                            enabled = currentChapterIndex > 0
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Previous")
                        }

                        // Dropdown chọn chapter
                        var expanded by remember { mutableStateOf(false) }
                        val selectedChapter = chapters.get(currentChapterIndex)?.chapterName

                        Box {
                            TextButton(onClick = { expanded = true }) {
                                Text("Chapter $selectedChapter")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.heightIn(max = 200.dp)
                            ) {
                                chapters.forEachIndexed { index, chapter ->
                                    DropdownMenuItem(
                                        text = { Text("Chapter ${chapter?.chapterName}") },
                                        onClick = {
                                            expanded = false
                                            onChapterChange(index)
                                        }
                                    )
                                }
                            }
                        }

                        // Nút next
                        IconButton(
                            onClick = {
                                if (currentChapterIndex < chapters.size - 1) {
                                    onChapterChange(currentChapterIndex + 1)
                                }
                            },
                            enabled = currentChapterIndex < chapters.size - 1
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Next")
                        }
                    }
                }
            }
        }

    ) { padding ->
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            var images = response?.data?.item?.chapterImage ?: emptyList<ChapterImage>()
            items(images?.size ?:0) { index ->
                val url = "${response?.data?.domainCdn}/${response?.data?.item?.chapterPath}/${images?.get(index)?.imageFile}"
                Box( modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.Gray)) {
                    SubcomposeAsyncImage(
                        model = "$url ",
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth(),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp) // giữ chỗ trước khi ảnh load
                                    .background(Color.Black.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White)
                            }
                        },
                    )
                }

            }

        }
    }
}
