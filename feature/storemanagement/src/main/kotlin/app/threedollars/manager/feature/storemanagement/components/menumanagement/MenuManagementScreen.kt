package app.threedollars.manager.feature.storemanagement.components.menumanagement

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.net.toUri
import app.threedollars.common.ext.getResourceUri
import app.threedollars.common.ui.CircleProgressBar
import app.threedollars.common.ui.Gray0
import app.threedollars.common.ui.Gray30
import app.threedollars.common.ui.Gray5
import app.threedollars.common.ui.Gray70
import app.threedollars.common.ui.Green
import app.threedollars.common.ui.Red
import app.threedollars.manager.feature.storemanagement.ContentUriToRequestBody
import app.threedollars.manager.feature.storemanagement.DialogType
import app.threedollars.manager.feature.storemanagement.R
import app.threedollars.manager.feature.storemanagement.ScreenType
import app.threedollars.manager.feature.storemanagement.components.reorder.rememberLazyListReorderState
import app.threedollars.manager.feature.storemanagement.components.reorder.reorderDragHandle
import app.threedollars.manager.feature.storemanagement.model.BossStorePatchModel
import app.threedollars.manager.feature.storemanagement.model.BossStoreRetrieveVo
import app.threedollars.manager.feature.storemanagement.model.MenuModel
import app.threedollars.manager.feature.storemanagement.model.toModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import okhttp3.RequestBody

@Composable
internal fun MenuManagementScreen(
    bossStoreRetrieve: BossStoreRetrieveVo,
    dialogType: DialogType,
    onMenuPatch: (BossStorePatchModel) -> Unit,
    onScreenTypeUpdate: (ScreenType) -> Unit,
) {
    var menuList by remember { mutableStateOf(bossStoreRetrieve.menus.map { it.toModel() }) }
    var isDeleteMode by remember { mutableStateOf(false) }
    var isAllDeleteClicked by remember { mutableStateOf(false) }
    var showIncomplete by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Gray0),
    ) {
        TopBar(onScreenTypeUpdate = onScreenTypeUpdate)
        MenuCountHeader(
            menuSize = menuList.size,
            isDeleteMode = isDeleteMode,
            onDeleteClick = {
                if (isDeleteMode) isAllDeleteClicked = true else isDeleteMode = true
            },
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 24.dp),
        ) {
            MenuEditList(
                menuList = menuList,
                isDeleteMode = isDeleteMode,
                showIncomplete = showIncomplete,
                onMenuChange = { changed -> menuList = menuList.replaced(changed) },
                onMenuDelete = { id -> menuList = menuList.filterNot { it.id == id } },
                onMenuMove = { fromKey, toKey -> menuList = menuList.movedById(fromKey, toKey) },
                onMenuAdd = { menuList = menuList + MenuModel() },
            )
            if (dialogType == DialogType.LOADING_DIALOG) {
                CircleProgressBar(modifier = Modifier.align(Alignment.Center))
            }
            if (isAllDeleteClicked) {
                Spacer(
                    modifier = Modifier
                        .matchParentSize()
                        .background(color = Color.Gray.copy(alpha = .1f)),
                )
                DeleteDialog(
                    modifier = Modifier.align(Alignment.Center),
                    onCancelListener = { isAllDeleteClicked = false },
                    onAgreeListener = {
                        isDeleteMode = false
                        isAllDeleteClicked = false
                        menuList = listOf()
                    },
                )
            }
        }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green,
                contentColor = Color.White
            ),
            onClick = {
                when {
                    isDeleteMode -> isDeleteMode = false
                    menuList.any { it.isIncomplete } -> showIncomplete = true
                    else -> onMenuPatch(BossStorePatchModel(bossStoreId = bossStoreRetrieve.bossStoreId, menus = menuList))
                }
            },
        ) {
            Text(
                text = if (isDeleteMode) "삭제 완료" else "저장하기",
                fontSize = 16.sp,
                fontWeight = FontWeight.W500
            )
        }
    }
}

@Composable
private fun MenuCountHeader(
    menuSize: Int,
    isDeleteMode: Boolean,
    onDeleteClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 60.dp, bottom = 16.dp),
    ) {
        Text(
            buildAnnotatedString {
                withStyle(style = SpanStyle(color = Gray70)) {
                    append("$menuSize/${MENU_MAX_COUNT}개")
                }
                append("의 메뉴가 등록되어 있습니다.")
            },
            modifier = Modifier.align(Alignment.CenterStart),
            color = Gray30,
            fontWeight = FontWeight.W500,
            fontSize = 14.sp,
        )
        Text(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable(onClick = onDeleteClick),
            text = if (isDeleteMode) "전체 삭제" else "삭제",
            fontSize = 14.sp,
            color = Red,
            fontWeight = FontWeight.W700,
        )
    }
}

@Composable
private fun MenuEditList(
    menuList: List<MenuModel>,
    isDeleteMode: Boolean,
    showIncomplete: Boolean,
    onMenuChange: (MenuModel) -> Unit,
    onMenuDelete: (Long) -> Unit,
    onMenuMove: (fromKey: Any, toKey: Any) -> Unit,
    onMenuAdd: () -> Unit,
) {
    val listState = rememberLazyListState()
    val reorderState = rememberLazyListReorderState(
        listState = listState,
        isMovable = { key -> key is Long },
        onMove = onMenuMove,
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
    ) {
        items(items = menuList, key = { it.id }) { menu ->
            val isDragging = reorderState.isDragging(menu.id)
            MenuEditRow(
                modifier = if (isDragging) {
                    Modifier
                        .zIndex(1f)
                        .graphicsLayer {
                            translationY = reorderState.dragOffset
                            scaleX = DRAGGING_SCALE
                            scaleY = DRAGGING_SCALE
                        }
                } else {
                    Modifier.animateItem()
                },
                menu = menu,
                isDeleteMode = isDeleteMode,
                isDragging = isDragging,
                isIncompleteShown = showIncomplete && menu.isIncomplete,
                dragHandleModifier = Modifier.reorderDragHandle(reorderState, menu.id),
                onMenuChange = onMenuChange,
                onDelete = { onMenuDelete(menu.id) },
            )
        }
        if (menuList.size < MENU_MAX_COUNT) {
            item(key = ADD_MENU_ITEM_KEY) {
                AddMenuButton(onClick = onMenuAdd)
            }
        }
    }
}

@Composable
private fun MenuEditRow(
    modifier: Modifier,
    menu: MenuModel,
    isDeleteMode: Boolean,
    isDragging: Boolean,
    isIncompleteShown: Boolean,
    dragHandleModifier: Modifier,
    onMenuChange: (MenuModel) -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .shadow(elevation = if (isDragging) 8.dp else 0.dp, shape = RoundedCornerShape(16.dp))
                .background(color = Color.White, shape = RoundedCornerShape(16.dp))
                .border(width = 1.dp, color = if (isIncompleteShown) Red else Color.White, shape = RoundedCornerShape(16.dp))
                .padding(12.dp),
        ) {
            Row {
                MenuPhoto(
                    modifier = Modifier,
                    defaultImage = if (menu.imageUrl.isNullOrEmpty()) {
                        R.drawable.ic_menu_default.getResourceUri(context)
                    } else {
                        menu.imageUrl.toUri()
                    },
                    onChangeUri = { onMenuChange(menu.copy(imageRequestBody = it)) },
                )
                MenuInputFields(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    menu = menu,
                    onMenuChange = onMenuChange,
                )
            }
            if (isIncompleteShown) {
                Text(
                    modifier = Modifier.padding(top = 16.dp),
                    text = stringResource(id = R.string.menu_incomplete_message),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W400,
                    color = Red,
                )
            }
        }
        if (isDeleteMode) {
            Image(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .clickable(onClick = onDelete),
                painter = painterResource(id = R.drawable.ic_delete_circle),
                contentDescription = "",
            )
        } else {
            Image(
                modifier = dragHandleModifier
                    .padding(start = 8.dp)
                    .size(32.dp)
                    .padding(4.dp),
                painter = painterResource(id = R.drawable.ic_drag_handle),
                contentDescription = stringResource(id = R.string.menu_reorder_handle),
            )
        }
    }
}

@Composable
private fun MenuInputFields(
    modifier: Modifier,
    menu: MenuModel,
    onMenuChange: (MenuModel) -> Unit,
) {
    var nameSelection by remember { mutableStateOf(TextRange(menu.name.orEmpty().length)) }
    Column(modifier = modifier) {
        MenuTextField(
            value = TextFieldValue(text = menu.name.orEmpty(), selection = nameSelection),
            placeholder = "메뉴를 입력해 주세요",
            keyboardType = KeyboardType.Text,
            onValueChange = { newValue ->
                if (newValue.text.length <= MENU_NAME_MAX_LENGTH) {
                    nameSelection = newValue.selection
                    onMenuChange(menu.copy(name = newValue.text))
                }
            },
        )
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val countText = menu.count?.toString().orEmpty()
            MenuTextField(
                modifier = Modifier.weight(MENU_COUNT_FIELD_WEIGHT),
                value = TextFieldValue(text = countText, selection = TextRange(countText.length)),
                placeholder = stringResource(id = R.string.menu_count_placeholder),
                keyboardType = KeyboardType.Number,
                suffix = stringResource(id = R.string.menu_count_unit),
                onValueChange = { newValue -> onMenuChange(menu.copy(count = parseMenuCount(newValue.text))) },
            )
            val priceText = formatMenuPrice(menu.price)
            MenuTextField(
                modifier = Modifier.weight(MENU_PRICE_FIELD_WEIGHT),
                value = TextFieldValue(text = priceText, selection = TextRange(menuPriceCursor(priceText))),
                placeholder = stringResource(id = R.string.menu_price_placeholder),
                keyboardType = KeyboardType.Number,
                onValueChange = { newValue -> onMenuChange(menu.copy(price = parseMenuPriceInput(previousText = priceText, newText = newValue.text))) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuTextField(
    value: TextFieldValue,
    placeholder: String,
    keyboardType: KeyboardType,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    suffix: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(8.dp)
    val colors = TextFieldDefaults.colors(
        focusedPlaceholderColor = Gray30,
        focusedContainerColor = Gray5,
        cursorColor = Gray30,
        disabledTextColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TextFieldDefaults.MinHeight),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.W400, color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(Gray30),
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            TextFieldDefaults.DecorationBox(
                value = value.text,
                innerTextField = innerTextField,
                enabled = true,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                interactionSource = interactionSource,
                placeholder = {
                    Text(text = placeholder, fontSize = 14.sp, fontWeight = FontWeight.W400, maxLines = 1)
                },
                suffix = suffix?.takeIf { value.text.isNotEmpty() }?.let { unit -> { Text(text = unit, fontSize = 14.sp) } },
                shape = shape,
                colors = colors,
                contentPadding = TextFieldDefaults.contentPaddingWithoutLabel(start = MENU_FIELD_HORIZONTAL_PADDING, end = MENU_FIELD_HORIZONTAL_PADDING),
                container = {
                    TextFieldDefaults.Container(
                        enabled = true,
                        isError = false,
                        interactionSource = interactionSource,
                        colors = colors,
                        shape = shape,
                    )
                },
            )
        },
    )
}

private val MENU_FIELD_HORIZONTAL_PADDING = 8.dp
private const val MENU_COUNT_FIELD_WEIGHT = 2f
private const val MENU_PRICE_FIELD_WEIGHT = 3f

@Composable
private fun AddMenuButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 24.dp)
            .border(width = 1.dp, brush = SolidColor(Green), shape = RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
    ) {
        Image(
            modifier = Modifier.align(Alignment.CenterVertically),
            painter = painterResource(id = R.drawable.ic_plus_circle),
            contentDescription = "",
        )
        Text(
            modifier = Modifier.padding(start = 8.dp, top = 14.dp, bottom = 14.dp),
            text = "메뉴 추가하기",
            fontWeight = FontWeight.W700,
            fontSize = 14.sp,
            color = Green,
        )
    }
}

private const val ADD_MENU_ITEM_KEY = "add_menu"
private const val DRAGGING_SCALE = 1.02f

@Composable
private fun TopBar(
    onScreenTypeUpdate: (ScreenType) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 24.dp
            ),
    ) {
        Image(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clickable {
                    onScreenTypeUpdate(ScreenType.STORE_INFO)
                },
            painter = painterResource(id = R.drawable.ic_back),
            contentDescription = "",
        )
        Text(
            modifier = Modifier.align(Alignment.Center),
            text = "메뉴 관리",
            fontSize = 16.sp,
            color = Color.Black,
        )
    }
}

@Composable
fun MenuPhoto(
    modifier: Modifier,
    defaultImage: Uri,
    onChangeUri: (RequestBody) -> Unit,
) {
    val context = LocalContext.current
    var selectImage by remember {
        mutableStateOf(defaultImage)
    }
    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                selectImage = uri
                onChangeUri(ContentUriToRequestBody(context, uri))
            }
        }
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(selectImage)
            .crossfade(true)
            .build(),
        placeholder = painterResource(R.drawable.ic_menu_default),
        contentDescription = "",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .width(118.dp)
            .height(118.dp)
            .clip(shape = RoundedCornerShape(16.dp))
            .clickable {
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
    )
}

@Composable
fun DeleteDialog(modifier: Modifier = Modifier, onCancelListener: () -> Unit, onAgreeListener: () -> Unit) {
    Surface(
        modifier = modifier
            .fillMaxWidth(0.8f)
            .wrapContentHeight(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
    ) {
        Column {
            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth(),
            )

            Text(
                text = "전체 메뉴를 삭제하시겠습니까?",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentSize()
                    .padding(vertical = 8.dp),
                fontSize = 14.sp,
            )
            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth(),
            )
            Row {
                Button(
                    onClick = { onCancelListener() },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .align(Alignment.CenterVertically),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color.White,
                        containerColor = Gray70,
                    ),
                ) {
                    Text(
                        text = "취소",
                        fontSize = 14.sp
                    )
                }
                Button(
                    onClick = { onAgreeListener() },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .align(Alignment.CenterVertically),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        contentColor = Color.White,
                        containerColor = Green,
                    ),
                ) {
                    Text(
                        text = "삭제",
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .fillMaxWidth(),
            )
        }
    }
}
