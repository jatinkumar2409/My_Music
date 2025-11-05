package com.example.mymusic.widgets

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mymusic.utility.Utility


@Composable
fun PLaylistWidget(showDialog : MutableState<Boolean> = mutableStateOf(true), playlistName : MutableState<String> = mutableStateOf("") , onCreateClick :() -> Unit , onAddClick : () -> Unit) {
    Dialog(onDismissRequest = {
        showDialog.value = false
    }) {
        val keyboardController = LocalSoftwareKeyboardController.current
        playlistName.value = ""
        Card(colors = CardDefaults.cardColors(if (isSystemInDarkTheme()) Color.Gray else Color.White)) {
            Column(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
                Text(
                    text = "Create Playlist",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = playlistName.value,
                    onValueChange = {
                        playlistName.value = it
                    },
                    maxLines = 1,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboardController?.hide()
                    }),
                    placeholder = { Text(text = "Playlist Name") },
                    modifier = Modifier.fillMaxWidth().padding(4.dp))
                Row(modifier = Modifier.align(Alignment.End)) {
                    TextButton(
                        onClick = {
                            if (playlistName.value.trim().isNotEmpty()) {
                                onCreateClick()
                            }
                        },
                    ) {
                        Text(text = "Create", color = Utility.themeColor)
                    }
                    Button(onClick = {
                        if (playlistName.value.isNotEmpty()) {

                            onAddClick()
                        }
                    },
                        colors = ButtonDefaults.buttonColors(containerColor = Utility.themeColor)) {
                        Text(text = "Add Songs")

                    }
                }
            }
        }
    }
}