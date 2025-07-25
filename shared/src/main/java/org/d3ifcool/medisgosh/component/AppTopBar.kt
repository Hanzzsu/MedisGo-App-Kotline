package org.d3ifcool.medisgosh.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.d3ifcool.medisgosh.R
import org.d3ifcool.medisgosh.util.ResponseStatus

@Composable
fun AppTopBar(
    modifier: Modifier = Modifier,
    imageUrl: String = "",
    showLogout: Boolean = false,
    hideAppLogo: Boolean = false,
    hideUserPicture: Boolean = false,
    state: ResponseStatus = ResponseStatus.IDLE,
    onLogout: () -> Unit = {},
    onStateChange: (ResponseStatus) -> Unit = {},
    onProfileClicked: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (!hideAppLogo && !hideUserPicture) Arrangement.SpaceBetween else Arrangement.End
    ) {
        if (!hideAppLogo)
            Image(
                modifier = Modifier.size(74.dp, 81.dp),
                imageVector = ImageVector.vectorResource(id = R.drawable.app_logo_default),
                contentDescription = null
            )
        Row(
            horizontalArrangement = if (!hideUserPicture) Arrangement.spacedBy(8.dp) else Arrangement.End,
        ) {
            if (!hideUserPicture)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable {
                            onProfileClicked()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (state == ResponseStatus.LOADING) {
                        AppCircularLoading(color = Color.Black, size = 30.dp)
                    }
                    AsyncImage(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape),
                        model = imageUrl,
                        contentDescription = "User's Profile Photo",
                        error = painterResource(R.drawable.account_circle),
                        placeholder = painterResource(R.drawable.account_circle),
                        contentScale = ContentScale.Crop,
                        onLoading = {
                            onStateChange(ResponseStatus.LOADING)
                        },
                        onError = {
                            onStateChange(ResponseStatus.FAILED)
                        },
                        onSuccess = {
                            onStateChange(ResponseStatus.SUCCESS)
                        }
                    )
                }
            if (showLogout) {
                IconButton(
                    modifier = Modifier.size(50.dp),
                    onClick = {
                        onLogout()
                    }) {
                    Icon(
                        painter = painterResource(R.drawable.exit_svgrepo_com),
                        contentDescription = "Logout Button",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}