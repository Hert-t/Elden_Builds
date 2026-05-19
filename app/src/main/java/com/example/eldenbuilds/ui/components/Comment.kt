package com.example.eldenbuilds.ui.components

import com.example.eldenbuilds.R
import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.eldenbuilds.model.Comment
import java.text.SimpleDateFormat

@SuppressLint("SimpleDateFormat")
@Composable
fun CommentItem(comment: Comment) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = comment.userId,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = SimpleDateFormat("dd/MM/yy").format(comment.timestamp), // Se eliminó .toString()
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
        Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun CommentDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var commentText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_comment)) },
        text = {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                label = { Text(stringResource(R.string.dialog_comment_label)) },
                modifier = Modifier.height(120.dp).fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(commentText) }, enabled = commentText.isNotBlank()) {
                Text(stringResource(R.string.btn_publish))
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        }
    )
}