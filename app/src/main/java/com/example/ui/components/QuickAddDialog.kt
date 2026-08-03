package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

enum class QuickActionType {
    ADD_WORKER,
    MARK_ATTENDANCE,
    GIVE_ADVANCE,
    ADD_WORK_RECORD,
    RECEIVE_PAYMENT
}

@Composable
fun QuickAddDialog(
    onDismiss: () -> Unit,
    onSelectAction: (QuickActionType) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quick_add_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
            ) {
                Text(
                    text = "तुरुन्त थप्नुहोस् (Quick Add)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                QuickOptionRow(
                    icon = Icons.Default.GroupAdd,
                    title = "नयाँ मिस्त्री थप्नुहोस्",
                    subtitle = "मिस्त्रीको नाम, कामको प्रकार र दैनिक ज्याला",
                    onClick = {
                        onSelectAction(QuickActionType.ADD_WORKER)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))

                QuickOptionRow(
                    icon = Icons.Default.CheckCircle,
                    title = "हाजिरी जनाउनुहोस्",
                    subtitle = "उपस्थित, अनुपस्थित वा आधा दिन",
                    onClick = {
                        onSelectAction(QuickActionType.MARK_ATTENDANCE)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))

                QuickOptionRow(
                    icon = Icons.Default.AttachMoney,
                    title = "मिस्त्रीलाई पेस्की दिनुहोस्",
                    subtitle = "पेस्की रकम र विवरण",
                    onClick = {
                        onSelectAction(QuickActionType.GIVE_ADVANCE)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))

                QuickOptionRow(
                    icon = Icons.Default.Construction,
                    title = "कामको विवरण थप्नुहोस्",
                    subtitle = "कामको नाम, पिस/फिट, परिमाण र दर",
                    onClick = {
                        onSelectAction(QuickActionType.ADD_WORK_RECORD)
                        onDismiss()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))

                QuickOptionRow(
                    icon = Icons.Default.Payment,
                    title = "प्राप्त भुक्तानी जनाउनुहोस्",
                    subtitle = "कम्पनी/ग्राहकबाट रकम प्राप्ति",
                    onClick = {
                        onSelectAction(QuickActionType.RECEIVE_PAYMENT)
                        onDismiss()
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
