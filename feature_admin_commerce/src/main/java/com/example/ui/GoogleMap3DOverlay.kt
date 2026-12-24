package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.BuildConfig
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberMarkerState

enum class SocialMapLayer(val label: String) {
    HYBRID("Satellite"),
    DARK("Dark 3D"),
    NORMAL("Streets"),
    TERRAIN("Terrain")
}

fun isGoogleMapsKeyConfigured(): Boolean {
    val key = runCatching { BuildConfig.MAPS_API_KEY }.getOrDefault("").trim()
    return key.isNotBlank() &&
        !key.startsWith("YOUR_", ignoreCase = true) &&
        key != "MAPS_API_KEY_DEFAULT_VALUE"
}

private const val IOS_DARK_MAP_STYLE_JSON = """
[
  {"elementType":"geometry","stylers":[{"color":"#161b26"}]},
  {"elementType":"labels.icon","stylers":[{"visibility":"off"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#8fa2c2"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#111622"}]},
  {"featureType":"administrative.country","elementType":"geometry.stroke","stylers":[{"color":"#334155"}]},
  {"featureType":"administrative.locality","elementType":"labels.text.fill","stylers":[{"color":"#d8e2f3"}]},
  {"featureType":"poi","elementType":"labels.text.fill","stylers":[{"color":"#6f809b"}]},
  {"featureType":"poi.park","elementType":"geometry","stylers":[{"color":"#142423"}]},
  {"featureType":"road","elementType":"geometry.fill","stylers":[{"color":"#242c3c"}]},
  {"featureType":"road.arterial","elementType":"geometry","stylers":[{"color":"#2d374a"}]},
  {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#38bdf8"},{"lightness":-55}]},
  {"featureType":"transit","elementType":"geometry","stylers":[{"color":"#1f2937"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0b1322"}]},
  {"featureType":"water","elementType":"labels.text.fill","stylers":[{"color":"#476285"}]}
]
"""

@Composable
fun RealGoogleMap3DView(
    cameraPositionState: CameraPositionState,
    mapLayer: SocialMapLayer,
    is3DTiltEnabled: Boolean,
    showTraffic: Boolean,
    hasLocationPermission: Boolean,
    users: List<WorldMapUserMarker>,
    posts: List<CreatorMapPin>,
    selectedUserId: String?,
    selectedPostId: String?,
    onSelectUser: (WorldMapUserMarker) -> Unit,
    onSelectPin: (CreatorMapPin) -> Unit,
    modifier: Modifier = Modifier
) {
    val darkMapStyle = remember {
        runCatching { MapStyleOptions(IOS_DARK_MAP_STYLE_JSON) }.getOrNull()
    }

    val properties = remember(mapLayer, showTraffic, hasLocationPermission, darkMapStyle) {
        val type = when (mapLayer) {
            SocialMapLayer.HYBRID -> MapType.HYBRID
            SocialMapLayer.DARK -> MapType.NORMAL
            SocialMapLayer.NORMAL -> MapType.NORMAL
            SocialMapLayer.TERRAIN -> MapType.TERRAIN
        }
        MapProperties(
            isBuildingEnabled = true,
            isIndoorEnabled = true,
            isMyLocationEnabled = hasLocationPermission,
            isTrafficEnabled = showTraffic,
            mapType = type,
            mapStyleOptions = if (mapLayer == SocialMapLayer.DARK) darkMapStyle else null
        )
    }

    val uiSettings = remember {
        MapUiSettings(
            compassEnabled = true,
            myLocationButtonEnabled = false,
            zoomControlsEnabled = false,
            tiltGesturesEnabled = true,
            rotationGesturesEnabled = true,
            mapToolbarEnabled = false
        )
    }

    LaunchedEffect(is3DTiltEnabled) {
        val current = cameraPositionState.position
        val targetTilt = if (is3DTiltEnabled) 52f else 0f
        if (kotlin.math.abs(current.tilt - targetTilt) > 2f) {
            runCatching {
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newCameraPosition(
                        CameraPosition.Builder()
                            .target(current.target)
                            .zoom(current.zoom.coerceAtLeast(if (is3DTiltEnabled) 13.5f else 5f))
                            .bearing(current.bearing)
                            .tilt(targetTilt)
                            .build()
                    ),
                    durationMs = 550
                )
            }
        }
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = properties,
        uiSettings = uiSettings
    ) {
        // Live Friend / User Markers with Online Ring & @username Glass Pill
        users.forEach { user ->
            val markerState = rememberMarkerState(
                key = "gmap_user_${user.userId}",
                position = LatLng(user.lat, user.lon)
            )
            val isSelected = selectedUserId == user.userId
            val statusColor = if (user.isOnline) Color(0xFF00E676) else Color(0xFF94A3B8)
            val initials = user.username.take(2).uppercase()

            MarkerComposable(
                keys = arrayOf(user.userId, user.isOnline, isSelected),
                state = markerState,
                title = "@${user.username}",
                snippet = formatLastSeenLabel(user.isOnline, user.lastSeenMs),
                onClick = {
                    onSelectUser(user)
                    true
                }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF0095F6) else Color(0xE60B1120),
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) Color.White else statusColor.copy(alpha = 0.85f)
                        ),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Text(
                                text = "@${user.username.take(12)}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (user.isVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.size(2.dp))
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 34.dp else 28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .border(2.2.dp, statusColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Creator Video / Photo Pins
        posts.forEach { pin ->
            val markerState = rememberMarkerState(
                key = "gmap_post_${pin.postId}",
                position = LatLng(pin.lat, pin.lon)
            )
            val isSelected = selectedPostId == pin.postId
            MarkerComposable(
                keys = arrayOf(pin.postId, isSelected),
                state = markerState,
                title = "@${pin.username}",
                snippet = pin.locationName,
                onClick = {
                    onSelectPin(pin)
                    true
                }
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Color(0xFFFF3366) else Color(0xE6EE1D52),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.9f)),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (pin.isVideo) Icons.Default.PlayArrow else Icons.Default.Photo,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = pin.locationName.take(10).ifBlank { "Reel" },
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
