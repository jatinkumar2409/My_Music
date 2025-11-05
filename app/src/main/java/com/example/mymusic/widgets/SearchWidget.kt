package com.example.mymusic.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mymusic.utility.Utility


@Composable
fun SearchWidget(
    value : MutableState<String> = mutableStateOf("") ,
    onIconClick : () -> Unit,
    onValueChange : (String) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value.value ,
        onValueChange = {
            value.value = it
            onValueChange(it)
        } ,
        singleLine = true ,
        trailingIcon = {
            Icon(imageVector = Icons.Default.SearchOff , contentDescription = "Search" , modifier = Modifier.clickable{
                focus.clearFocus(true)
                onIconClick()
            } , tint = Utility.themeColor)
        } ,
        placeholder = {
            Text(text = "Search..")
        } ,
         keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text , imeAction = ImeAction.Done) ,
         keyboardActions = KeyboardActions(onDone = {
             keyboardController?.hide()
         }) ,
        modifier = Modifier.fillMaxWidth().padding(2.dp) ,
        shape = RoundedCornerShape(8.dp)

    )
}