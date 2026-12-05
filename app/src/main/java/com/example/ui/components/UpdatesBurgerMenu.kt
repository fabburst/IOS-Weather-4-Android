package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Updates
import com.example.ui.theme.GlassCardBackground
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.iOSBlue
import com.example.ui.theme.iOSRed

@Composable
fun UpdatesBurgerMenu(
  updates: Updates,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  val hasUpdate = updates.available != null

  Box(modifier = modifier) {
    Surface(
      onClick = { expanded = true },
      shape = CircleShape,
      color = Color.Black.copy(alpha = 0.35f),
    ) {
      BadgedBox(
        badge = {
          if (hasUpdate) {
            Badge(containerColor = iOSRed)
          }
        },
      ) {
        Icon(
          imageVector = Icons.Default.Menu,
          contentDescription = "Menu",
          tint = Color.White,
          modifier = Modifier.padding(10.dp),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      shape = RoundedCornerShape(16.dp),
      containerColor = GlassCardBackground.copy(alpha = 0.95f),
    ) {
      Column(
        modifier = Modifier
          .widthIn(min = 260.dp, max = 320.dp)
          .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        Text(
          text = "Version ${updates.installedName} (${updates.installedCode})",
          color = Color.White,
          style = MaterialTheme.typography.titleSmall,
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
          onClick = { updates.check(force = true) },
          enabled = !updates.busy,
        ) {
          Text("Rechercher une mise à jour", color = iOSBlue)
        }

        updates.status?.let { message ->
          Text(
            text = message,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(vertical = 4.dp),
          )
        }

        if (hasUpdate) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Nouvelle version ${updates.available} disponible",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
          )
          if (updates.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = updates.notes,
              color = Color.White.copy(alpha = 0.75f),
              style = MaterialTheme.typography.bodySmall,
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = {
              updates.install()
              expanded = false
            },
            enabled = !updates.busy,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("Installer")
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.White.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, GlassCardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Les mises à jour passent aussi par FabStore",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }
      }
    }
  }
}
