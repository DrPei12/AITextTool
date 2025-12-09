package com.example.aitexttool.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FloatingMenu(
    selectedText: String = "",
    aiResult: String = "",
    isExpanded: Boolean = false,
    isLoading: Boolean = false,
    onSearchClick: () -> Unit = {},
    onTranslateClick: () -> Unit = {},
    onExplainClick: () -> Unit = {},
    onCopyClick: () -> Unit = {},
    onCopyResultClick: () -> Unit = {},
    onCloseClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .widthIn(min = 280.dp, max = 340.dp)
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        color = Color.White,
        tonalElevation = 8.dp
    ) {
        Column {
            // Header row with action buttons
            Row(
                modifier = Modifier
                    .height(52.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Logo
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Logo",
                    tint = Color(0xFFFF5722),
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Action buttons
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MenuActionButton(Icons.Default.Search, "搜索", onSearchClick)
                    MenuActionButton(Icons.Outlined.Translate, "翻译", onTranslateClick)
                    MenuActionButton(Icons.Default.Description, "解释", onExplainClick)
                    MenuActionButton(Icons.Default.ContentCopy, "复制", onCopyClick)
                }

                // Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(Color.LightGray)
                )

                // Close button
                IconButton(
                    onClick = onCloseClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "关闭",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expanded result area
            if (isExpanded) {
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp, max = 300.dp) // Limit max height!
                ) {
                    if (isLoading) {
                        // Loading state
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFFFF5722)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "正在思考...",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    } else if (aiResult.isNotEmpty()) {
                        // Result with scroll
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(
                                text = aiResult,
                                fontSize = 14.sp,
                                color = Color.Black.copy(alpha = 0.9f),
                                lineHeight = 20.sp
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Bottom action row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Copy result button
                                TextButton(
                                    onClick = onCopyResultClick,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "复制结果",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color(0xFFFF5722)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "复制结果",
                                        fontSize = 12.sp,
                                        color = Color(0xFFFF5722)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                // Close button
                                TextButton(
                                    onClick = onCloseClick,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "关闭",
                                        modifier = Modifier.size(16.dp),
                                        tint = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "关闭",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuActionButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            modifier = Modifier.size(16.dp),
            tint = Color.Black.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FloatingMenuPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        FloatingMenu(
            aiResult = "这是一段测试结果文本，用于预览悬浮窗的显示效果。",
            isExpanded = true
        )
    }
}
