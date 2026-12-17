package app.threedollars.manager.feature.storemanagement.components.profile

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.BaseDialog
import app.threedollars.common.ext.toStringDefault
import app.threedollars.common.ui.CircleProgressBar
import app.threedollars.common.ui.FlowRow
import app.threedollars.common.ui.Gray0
import app.threedollars.common.ui.Gray30
import app.threedollars.common.ui.Green
import app.threedollars.common.ui.MildGreen
import app.threedollars.common.util.PhoneNumberUtils
import app.threedollars.manager.feature.storemanagement.ContentUriToRequestBody
import app.threedollars.manager.feature.storemanagement.R
import app.threedollars.manager.feature.storemanagement.ScreenType
import app.threedollars.manager.feature.storemanagement.components.sns.SnsAccountRoute
import app.threedollars.manager.feature.storemanagement.model.BossStoreRetrieveVo
import app.threedollars.manager.feature.storemanagement.model.StoreCategoriesVo

@Composable
internal fun ProfileEditScreen(
    bossStoreRetrieve: BossStoreRetrieveVo,
    storeCategories: List<StoreCategoriesVo>,
    selectedStoreCategories: List<String>,
    isSaving: Boolean,
    onScreenTypeUpdate: (ScreenType) -> Unit,
    onProfileSave: (ProfileSaveRequest) -> Unit,
    onStoreCategorySelected: (Int) -> Unit,
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf(bossStoreRetrieve.name.toStringDefault()) }
    var photoState by remember(bossStoreRetrieve.representativeImageUrls) {
        mutableStateOf(RepresentativePhotoState.from(bossStoreRetrieve.representativeImageUrls))
    }
    var sns by remember { mutableStateOf(bossStoreRetrieve.snsUrl.toStringDefault()) }
    var contactNumberValue by remember {
        val initialText = bossStoreRetrieve.contactNumbers.firstOrNull()?.number.toStringDefault()
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }
    val originalContactNumber = bossStoreRetrieve.contactNumbers.firstOrNull()?.number.toStringDefault()
    val isContactNumberChanged = contactNumberValue.text != originalContactNumber
    val isContactNumberValid = isContactNumberSavable(current = contactNumberValue.text, original = originalContactNumber)
    val contactNumberToSave = when {
        !isContactNumberChanged -> originalContactNumber
        PhoneNumberUtils.isCompletePhoneNumber(contactNumberValue.text) -> PhoneNumberUtils.toApiFormat(contactNumberValue.text)
        else -> ""
    }

    val originalForm = ProfileEditForm(
        name = bossStoreRetrieve.name,
        snsUrl = normalizeSnsUrl(bossStoreRetrieve.snsUrl),
        categoryIds = bossStoreRetrieve.categories.map { it.categoryId },
        contactNumber = originalContactNumber,
        photos = RepresentativePhotoState.from(bossStoreRetrieve.representativeImageUrls),
    )
    val patch = ProfileEditForm(
        name = name,
        snsUrl = normalizeSnsUrl(sns),
        categoryIds = selectedStoreCategories,
        contactNumber = contactNumberToSave,
        photos = photoState,
    ).toPatch(original = originalForm)

    val isSnsUrlValid = isSnsUrlSavable(current = sns, original = bossStoreRetrieve.snsUrl.toStringDefault())
    val isEnable = (patch.hasChanges || isContactNumberChanged) && isContactNumberValid && isSnsUrlValid && photoState.count > 0 && !isSaving

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize(1f)
                .background(Gray0)
        ) {
            ProfileEditTop(
                onScreenTypeUpdate = onScreenTypeUpdate
            )
            ProfileEditContents(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(
                            topStart = 32.dp,
                            topEnd = 32.dp
                        )
                    ),
                storeId = bossStoreRetrieve.bossStoreId,
                storeCategories = storeCategories,
                name = name,
                photoState = photoState,
                sns = sns,
                contactNumberValue = contactNumberValue,
                onChangeName = { name = it },
                onPhotosAdd = { photoState = photoState.add(it) },
                onPhotoDelete = { photoState = photoState.remove(it) },
                onPhotoMove = { from, to -> photoState = photoState.move(from, to) },
                onChangeSNS = { sns = it },
                onChangeContactNumber = { contactNumberValue = it },
                onStoreCategorySelected = onStoreCategorySelected
            )

            ProfileEditBottom(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                isEnable = isEnable,
                onClick = {
                    onProfileSave(
                        ProfileSaveRequest(
                            bossStoreId = bossStoreRetrieve.bossStoreId,
                            patch = patch,
                            photos = photoState,
                            newPhotoBodies = photoState.uploadTargets.map { photo ->
                                ContentUriToRequestBody(context, Uri.parse(photo.uri))
                            },
                        )
                    )
                }
            )
        }
        if (isSaving) {
            CircleProgressBar(modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
internal fun ProfileEditTop(
    onScreenTypeUpdate: (ScreenType) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(modifier = Modifier
            .wrapContentWidth()
            .padding(start = 16.dp),
            onClick = {
                onScreenTypeUpdate(ScreenType.STORE_INFO)
            }) {
            Image(
                painter = painterResource(id = R.drawable.ic_back),
                contentDescription = ""
            )
        }
        Text(
            modifier = Modifier.fillMaxWidth(0.8f),
            text = "대표 정보 수정",
            color = Color.Black,
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
        )
    }
}

@Preview
@Composable
fun ProfileEditBottom(
    modifier: Modifier = Modifier,
    isEnable: Boolean = false,
    onClick: () -> Unit = {},
) {
    Button(
        modifier = modifier.height(64.dp),
        onClick = { if (isEnable) onClick() },
        colors = ButtonDefaults.buttonColors(
            contentColor = Color.White,
            containerColor = if (isEnable) Green else Gray30
        ),
        content = {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "저장하기",
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    )
}

@Composable
internal fun ProfileEditContents(
    modifier: Modifier = Modifier,
    storeId: String,
    storeCategories: List<StoreCategoriesVo>,
    name: String,
    photoState: RepresentativePhotoState,
    sns: String,
    contactNumberValue: TextFieldValue,
    onChangeName: (String) -> Unit,
    onPhotosAdd: (List<String>) -> Unit,
    onPhotoDelete: (Int) -> Unit,
    onPhotoMove: (Int, Int) -> Unit,
    onChangeSNS: (String) -> Unit,
    onChangeContactNumber: (TextFieldValue) -> Unit,
    onStoreCategorySelected: (Int) -> Unit,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier.verticalScroll(scrollState)
    ) {
        StoreNameTextFieldContent(
            name = name,
            onChangeText = onChangeName
        )
        ProFileTitleTextContent(
            titleText = "카테고리 선택",
            explanationText = "최대 3개",
            isExplanationText = true
        )
        CategoryGrid(
            storeCategories = storeCategories,
            onStoreCategorySelected = onStoreCategorySelected
        )
        ProFileTitleTextContent(
            titleText = stringResource(id = R.string.store_photo_section_title),
            isExplanationText = false
        )
        RepresentativePhotoSection(
            state = photoState,
            onPhotosAdd = onPhotosAdd,
            onPhotoDelete = onPhotoDelete,
            onPhotoMove = onPhotoMove,
        )
        SnsAccountRoute(
            storeId = storeId,
            addressInput = {
                DefaultTextFieldContent(
                    default = sns,
                    hint = stringResource(id = R.string.sns_address_hint),
                    maxLength = SNS_URL_MAX_LENGTH,
                    keyboardType = KeyboardType.Uri,
                    onChangeText = onChangeSNS
                )
            }
        )
        ProFileTitleTextContent(
            titleText = "연락처",
            isExplanationText = false,
            isRequired = false
        )
        PhoneNumberTextField(
            phoneNumberValue = contactNumberValue,
            onPhoneNumberChange = onChangeContactNumber
        )
        Spacer(modifier = Modifier.height(44.dp))
    }
}

@Preview
@Composable
fun StoreNameTextFieldContent(
    name: String = "",
    onChangeText: (String) -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        ProFileTitleTextContent(
            titleText = "가게 이름",
            explanationText = "공백 포함 최대 20자",
            isExplanationText = true
        )
        DefaultTextFieldContent(
            default = name,
            hint = "가게 이름을 입력해 주세요.",
            onChangeText = onChangeText,
            imeAction = ImeAction.Next
        )
    }
}

@Composable
fun CategoryGrid(
    storeCategories: List<StoreCategoriesVo>,
    onStoreCategorySelected: (Int) -> Unit,
) {
    FlowRow(
        horizontalGap = 8.dp,
        modifier = Modifier.padding(16.dp)
    ) {
        storeCategories.forEachIndexed { index, storeCategoriesVo ->
            Button(
                modifier = Modifier.wrapContentSize(),
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
                onClick = { onStoreCategorySelected(index) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    contentColor = if (storeCategoriesVo.isSelected) Color.White else Green,
                    containerColor = if (storeCategoriesVo.isSelected) Green else MildGreen
                )
            ) {
                Text(
                    text = storeCategoriesVo.name,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PhoneNumberTextField(
    phoneNumberValue: TextFieldValue,
    onPhoneNumberChange: (TextFieldValue) -> Unit,
) {
    val phoneNumber = phoneNumberValue.text
    val isValid = PhoneNumberUtils.isValidPhoneNumberInput(phoneNumber)
    val isComplete = PhoneNumberUtils.isCompletePhoneNumber(phoneNumber)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        DefaultTextFieldContent(
            value = phoneNumberValue,
            hint = "고객들에게 알리고 싶은 연락처를 적어주세요!",
            maxLength = CONTACT_NUMBER_MAX_LENGTH,
            keyboardType = KeyboardType.Phone,
            onValueChange = { newValue ->
                if (PhoneNumberUtils.isValidPhoneNumberInput(newValue.text)) {
                    val formattedText = PhoneNumberUtils.formatPhoneNumber(newValue.text)
                    val newTextFieldValue = TextFieldValue(
                        text = formattedText,
                        selection = TextRange(formattedText.length)
                    )
                    onPhoneNumberChange(newTextFieldValue)
                }
            }
        )

        if (phoneNumber.isNotEmpty() && !isValid) {
            Text(
                text = stringResource(id = R.string.contact_number_invalid),
                color = androidx.compose.ui.graphics.Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp)
            )
        } else if (phoneNumber.isNotEmpty() && !isComplete) {
            Text(
                text = stringResource(id = R.string.contact_number_incomplete),
                color = Gray30,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp)
            )
        }
    }
}

private const val CONTACT_NUMBER_MAX_LENGTH = 14
