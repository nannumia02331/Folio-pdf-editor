package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.FileCopy
import androidx.compose.material.icons.filled.HideSource
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppLanguage
import com.example.model.localized
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CobaltTertiary
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TerracottaPrimary

enum class ToolAction {
    SCAN_DOC,
    IMAGES_TO_PDF,
    CREATE_TEMPLATE,
    PDF_TO_IMAGES,
    MERGE,
    SPLIT,
    COMPRESS,
    ORGANIZE,
    WATERMARK,
    REDACT,
    SIGN,
    LOCK_PDF,
    OPEN_AI_STUDIO
}

private data class ToolTileData(
    val action: ToolAction,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun ToolsScreen(
    language: AppLanguage,
    onToolSelected: (ToolAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val createGroup = listOf(
        ToolTileData(ToolAction.SCAN_DOC, "Camera Scan", "ক্যামেরা স্ক্যান", "Capture page to PDF", "ছবি তুলে PDF করুন", Icons.Filled.DocumentScanner, TerracottaPrimary),
        ToolTileData(ToolAction.IMAGES_TO_PDF, "Images → PDF", "ছবি → PDF", "Combine gallery photos", "একাধিক ছবি যুক্ত করুন", Icons.Filled.Collections, EmeraldSuccess),
        ToolTileData(ToolAction.CREATE_TEMPLATE, "Create Blank", "নতুন টেমপ্লেট", "Lined, grid & invoice", "দাগ টানা ও ইনভয়েস", Icons.Filled.AddBox, CobaltTertiary),
        ToolTileData(ToolAction.PDF_TO_IMAGES, "PDF → PNG", "PDF → ছবি", "Export pages as images", "পৃষ্ঠা ছবি হিসেবে নিন", Icons.Filled.Image, AmberWarning),
    )
    val organizeGroup = listOf(
        ToolTileData(ToolAction.MERGE, "Merge PDFs", "PDF একত্র করুন", "Combine multiple files", "একাধিক PDF জোড়া দিন", Icons.Filled.MergeType, TerracottaPrimary),
        ToolTileData(ToolAction.SPLIT, "Split & Extract", "পৃষ্ঠা আলাদা করুন", "Save selected ranges", "নির্দিষ্ট পৃষ্ঠা বের করুন", Icons.Filled.CallSplit, CobaltTertiary),
        ToolTileData(ToolAction.COMPRESS, "Compress PDF", "ফাইল ছোট করুন", "Reduce size & share", "সাইজ কমিয়ে শেয়ার করুন", Icons.Filled.Compress, EmeraldSuccess),
        ToolTileData(ToolAction.ORGANIZE, "Organize Pages", "পৃষ্ঠা সাজান", "Reorder, rotate & delete", "ঘোরান, মুছুন ও সাজান", Icons.Filled.ViewCarousel, Color(0xFF5D4037)),
    )
    val protectGroup = listOf(
        ToolTileData(ToolAction.SIGN, "Fill & Sign", "স্বাক্ষর করুন", "Draw or stamp signature", "স্বাক্ষর ও তারিখ দিন", Icons.Filled.Draw, EmeraldSuccess),
        ToolTileData(ToolAction.REDACT, "Redact Info", "তথ্য গোপন করুন", "Permanent black boxes", "স্থায়ীভাবে মুছে ফেলুন", Icons.Filled.HideSource, CrimsonError),
        ToolTileData(ToolAction.WATERMARK, "Watermark", "ওয়াটারমার্ক", "Stamp text & page #", "টেক্সট ও পৃষ্ঠা নম্বর", Icons.Filled.WaterDrop, CobaltTertiary),
        ToolTileData(ToolAction.LOCK_PDF, "Protect Vault", "PIN লক করুন", "Lock sensitive PDFs", "নিরাপদ লক যোগ করুন", Icons.Filled.Lock, AmberWarning),
    )

    val aiPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_banner_1798133136475)
    } else null

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column {
                    Text(
                        text = localized(language, "All PDF Tools", "সব PDF টুলস"),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = localized(
                            language,
                            "Complete studio toolkit included offline & with Gemini AI",
                            "অফলাইন এডিটিং ও Gemini AI সহ সম্পূর্ণ প্রিমিয়াম টুলকিট"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // AI Studio Promo Card
            item {
                Surface(
                    onClick = { onToolSelected(ToolAction.OPEN_AI_STUDIO) },
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF12161E),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tools_ai_studio_banner")
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = R.drawable.img_ai_banner_1798133136475,
                            contentDescription = "AI Studio artwork",
                            placeholder = aiPreview,
                            error = aiPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to Color(0xE012161E),
                                        0.7f to Color(0x8812161E),
                                        1f to Color(0x3312161E)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CobaltTertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = localized(language, "Gemini AI Studio", "Gemini AI স্টুডিও"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = localized(
                                        language,
                                        "Summarize, Translate to বাংলা, OCR Extract & Chat",
                                        "সারসংক্ষেপ, বাংলা অনুবাদ, OCR ও চ্যাট"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFDDE3F0)
                                )
                            }
                        }
                    }
                }
            }

            item {
                ToolSection(
                    title = localized(language, "Create & Convert", "তৈরি ও কনভার্ট"),
                    items = createGroup,
                    language = language,
                    onClick = onToolSelected
                )
            }
            item {
                ToolSection(
                    title = localized(language, "Organize & Optimize", "সাজান ও অপ্টিমাইজ"),
                    items = organizeGroup,
                    language = language,
                    onClick = onToolSelected
                )
            }
            item {
                ToolSection(
                    title = localized(language, "Sign, Edit & Protect", "স্বাক্ষর, এডিট ও সুরক্ষা"),
                    items = protectGroup,
                    language = language,
                    onClick = onToolSelected
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ToolSection(
    title: String,
    items: List<ToolTileData>,
    language: AppLanguage,
    onClick: (ToolAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { tile ->
                    Surface(
                        onClick = { onClick(tile.action) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_${tile.action.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tile.tint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = tile.titleEn,
                                    tint = tile.tint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (language == AppLanguage.BENGALI) tile.titleBn else tile.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (language == AppLanguage.BENGALI) tile.subtitleBn else tile.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
