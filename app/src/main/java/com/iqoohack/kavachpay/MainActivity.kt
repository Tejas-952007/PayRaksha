package com.iqoohack.kavachpay

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iqoohack.kavachpay.data.TxnEntity
import com.iqoohack.kavachpay.domain.AppLanguage
import com.iqoohack.kavachpay.domain.RiskLevel
import com.iqoohack.kavachpay.domain.RiskResult
import com.iqoohack.kavachpay.ui.MainViewModel
import com.iqoohack.kavachpay.ui.QrScannerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val NavyDeep = Color(0xFF0B132B)
private val TealDeep = Color(0xFF082E26)
private val SurfaceCanvas = Color(0xFFF1F5F9)
private val CardWhite = Color(0xFFFFFFFF)
private val InputBg = Color(0xFFF8FAFC)
private val BorderLight = Color(0xFFE2E8F0)
private val TextInk = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val EmeraldAccent = Color(0xFF10B981)
private val EmeraldSoftBg = Color(0xFFD1FAE5)
private val EmeraldDarkText = Color(0xFF065F46)
private val AmberWarn = Color(0xFFF59E0B)
private val CrimsonDanger = Color(0xFFEF4444)
private val CrimsonSoftBg = Color(0xFFFEE2E2)
private val CrimsonDarkText = Color(0xFF991B1B)

private enum class RakhsaTab { PROTECT, SIMULATE, ALERTS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B132B")),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.WHITE, android.graphics.Color.WHITE)
        )
        setContent {
            MaterialTheme {
                PayRakhsaApp()
            }
        }
    }
}

@Composable
fun PayRakhsaApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val language by vm.language.collectAsState()
    val onActiveCall by vm.onActiveCall.collectAsState()
    val chimeOnly by vm.chimeOnly.collectAsState()
    val isScanning by vm.isScanning.collectAsState()
    val riskResult by vm.riskResult.collectAsState()
    val nonUpiBanner by vm.nonUpiBanner.collectAsState()
    val recentTxns by vm.recentTxns.collectAsState()

    var activeTab by remember { mutableStateOf(RakhsaTab.PROTECT) }
    var screenShareGuard by remember { mutableStateOf(true) }
    var scamsBlockedCount by remember { mutableIntStateOf(14) }
    var amountSavedTotal by remember { mutableIntStateOf(42500) }

    LaunchedEffect(riskResult) {
        val res = riskResult ?: return@LaunchedEffect
        if (res.level != RiskLevel.SAFE) {
            scamsBlockedCount += 1
            amountSavedTotal += (res.payload.amount?.toInt() ?: 0)
        }
    }

    Scaffold(
        containerColor = SurfaceCanvas,
        topBar = {
            // Crisp Deep-Navy Top Header matching reference
            Surface(color = NavyDeep, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "PayRakhsa Logo",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                        append("Pay")
                                    }
                                    withStyle(SpanStyle(color = EmeraldAccent, fontWeight = FontWeight.ExtraBold)) {
                                        append("Rakhsa")
                                    }
                                },
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Real-Time Fraud Defence",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = vm::toggleAudioMode,
                            color = Color(0xFF132247),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFF23386B))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (chimeOnly) Icons.Default.MusicNote else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (chimeOnly) "Chime" else language.label,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFF0A2E25),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldAccent)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "LIVE",
                                    color = EmeraldAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            PayRakhsaBottomBar(
                activeTab = activeTab,
                onSelectTab = {
                    if (riskResult != null) vm.resetScan()
                    activeTab = it
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (riskResult != null) {
                RiskVerdictScreen(
                    result = riskResult!!,
                    language = language,
                    onReplayVoice = vm::replayAlert,
                    onMarkPaid = vm::logSimulatedPayment,
                    onOpenUpiApp = { rawUri ->
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rawUri)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "No UPI app installed", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onScanNext = vm::resetScan
                )
            } else {
                when (activeTab) {
                    RakhsaTab.PROTECT -> ProtectHomeContent(
                        scamsBlocked = scamsBlockedCount,
                        amountSaved = amountSavedTotal,
                        onActiveCall = onActiveCall,
                        screenShareGuard = screenShareGuard,
                        language = language,
                        onToggleCall = vm::toggleActiveCallSimulation,
                        onToggleScreenShare = { screenShareGuard = !screenShareGuard },
                        onSelectLang = vm::setLanguage,
                        onCheckPayment = { vpa, amt ->
                            val cleanVpa = vpa.trim()
                            val uri = "upi://pay?pa=$cleanVpa&pn=${Uri.encode(cleanVpa.substringBefore("@"))}&am=${amt.trim()}&cu=INR"
                            vm.inspectCollectRequest(cleanVpa, cleanVpa.substringBefore("@"), amt, "Quick Check", onActiveCall)
                            uri
                        },
                        onOpenScanner = { activeTab = RakhsaTab.SIMULATE }
                    )
                    RakhsaTab.SIMULATE -> SimulateAndScanContent(
                        hasCameraPermission = hasCameraPermission,
                        isScanning = isScanning,
                        onActiveCall = onActiveCall,
                        nonUpiBanner = nonUpiBanner,
                        onGrantCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        onQrDetected = vm::onQrScanned,
                        onSimulateCollect = { vpa, name, amt, note, call ->
                            vm.inspectCollectRequest(vpa, name, amt, note, call)
                        }
                    )
                    RakhsaTab.ALERTS -> AlertsHistoryContent(recentTxns)
                }
            }
        }
    }
}

@Composable
private fun ProtectHomeContent(
    scamsBlocked: Int,
    amountSaved: Int,
    onActiveCall: Boolean,
    screenShareGuard: Boolean,
    language: AppLanguage,
    onToggleCall: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onSelectLang: (AppLanguage) -> Unit,
    onCheckPayment: (String, String) -> Unit,
    onOpenScanner: () -> Unit
) {
    var vpaInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Dark Navy Protection Status Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(NavyDeep, TealDeep)
                    )
                )
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PROTECTION STATUS",
                            color = EmeraldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "PayRakhsa Active",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Scanning UPI & wallet requests before PIN entry.",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A332A))
                            .border(1.dp, EmeraldAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Color(0x22FFFFFF))
                Spacer(Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SCAMS BLOCKED", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text("$scamsBlocked", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AMOUNT SAVED", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text("₹$amountSaved", color = EmeraldAccent, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // 2. Quick Payment Check White Card
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quick Payment Check", color = TextInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Surface(color = EmeraldSoftBg, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = "Pre-PIN API",
                            color = EmeraldDarkText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "Test any UPI ID or scan QR before you pay.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = vpaInput,
                    onValueChange = { vpaInput = it },
                    placeholder = { Text("e.g. refund.help@yb1 or shop@okaxis", color = TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg,
                        focusedBorderColor = EmeraldAccent,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextInk,
                        unfocusedTextColor = TextInk
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        placeholder = { Text("₹ Amount (5000)", color = TextSecondary, fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = InputBg,
                            unfocusedContainerColor = InputBg,
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = BorderLight,
                            focusedTextColor = TextInk,
                            unfocusedTextColor = TextInk
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            val target = vpaInput.ifBlank { "refund.help@yb1" }
                            val amt = amountInput.ifBlank { "5000" }
                            onCheckPayment(target, amt)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = Color.White),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Check Risk", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                // Quick Chips: Try Scam ID | Try Safe Merchant | Scan QR
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = {
                            vpaInput = "refund.help@yb1"
                            amountInput = "4999"
                            onCheckPayment("refund.help@yb1", "4999")
                        },
                        color = CrimsonSoftBg,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Try Scam ID",
                            color = CrimsonDarkText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        onClick = {
                            vpaInput = "ganeshkirana@okaxis"
                            amountInput = "150"
                            onCheckPayment("ganeshkirana@okaxis", "150")
                        },
                        color = EmeraldSoftBg,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Try Safe Merchant",
                            color = EmeraldDarkText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        onClick = onOpenScanner,
                        color = Color(0xFFE0E7FF),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Scan QR", color = NavyDeep, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Live Device Signals White Card
        Surface(
            color = CardWhite,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Live Device Signals", color = TextInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    val activeCount = 1 + (if (onActiveCall) 1 else 0) + (if (screenShareGuard) 1 else 0)
                    Text("$activeCount / 3 Active", color = TextSecondary, fontSize = 12.sp)
                }

                // Call Monitor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = AmberWarn, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Call Monitor (Impersonation)", color = TextInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Flags payments during active calls", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = onActiveCall,
                        onCheckedChange = { onToggleCall() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldAccent)
                    )
                }

                HorizontalDivider(color = BorderLight)

                // Screen-Share Guard
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ScreenShare, contentDescription = null, tint = EmeraldDarkText, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Screen-Share Guard", color = TextInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Offline TFLite + Sticker Edge Check", color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    Switch(
                        checked = screenShareGuard,
                        onCheckedChange = { onToggleScreenShare() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldAccent)
                    )
                }

                HorizontalDivider(color = BorderLight)

                // Offline Voice Language Selector
                Text("Offline Voice Language", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == language
                        Surface(
                            onClick = { onSelectLang(lang) },
                            color = if (selected) NavyDeep else InputBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) NavyDeep else BorderLight),
                            modifier = Modifier.weight(1f).height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(lang.label, color = if (selected) Color.White else TextInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimulateAndScanContent(
    hasCameraPermission: Boolean,
    isScanning: Boolean,
    onActiveCall: Boolean,
    nonUpiBanner: String?,
    onGrantCamera: () -> Unit,
    onQrDetected: (String, Boolean) -> Unit,
    onSimulateCollect: (String, String, String, String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("LIVE QR SCANNER & SCAM SIMULATOR", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, if (onActiveCall) CrimsonDanger else EmeraldAccent, RoundedCornerShape(18.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                QrScannerView(
                    isScanningActive = isScanning,
                    onQrDetected = onQrDetected,
                    modifier = Modifier.fillMaxSize()
                )
                ScannerReticleOverlay()
                Surface(
                    color = Color(0xCC0B132B),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (onActiveCall) "CALL GUARD ACTIVE • SCANNING QR" else "100% OFFLINE • STICKER GUARD READY",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else {
                Button(
                    onClick = onGrantCamera,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = NavyDeep)
                ) {
                    Text("Allow Camera Access", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (nonUpiBanner != null) {
            Surface(color = CrimsonSoftBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text(nonUpiBanner, color = CrimsonDarkText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(10.dp))
            }
        }

        // Simulation Modal Triggers matching Image 2 Guide
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimChip("Fake Collect", CrimsonSoftBg, CrimsonDarkText, Modifier.weight(1f)) {
                onSimulateCollect("kyc.verify@yb1", "SBI Bank Support", "4999", "Urgent KYC verify to receive refund", false)
            }
            SimChip("Call Scam", Color(0xFFFEF3C7), Color(0xFF92400E), Modifier.weight(1f)) {
                onSimulateCollect("support99@paytrn", "Amazon Refund", "2999", "Verify cashback", true)
            }
            SimChip("Safe Shop", EmeraldSoftBg, EmeraldDarkText, Modifier.weight(1f)) {
                onQrDetected("upi://pay?pa=ganeshkirana@okaxis&pn=Shri%20Ganesh%20Kirana&mc=5411&am=150&cu=INR", false)
            }
        }
    }
}

@Composable
private fun SimChip(label: String, bg: Color, fg: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(42.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AlertsHistoryContent(txns: List<TxnEntity>) {
    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("LOCAL VERIFIED & MONITORED LEDGER (${txns.size})", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        items(txns) { txn ->
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(txn.payeeName, color = TextInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(txn.payeeVpa, color = TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text(fmt.format(Date(txn.timestampMs)), color = TextSecondary, fontSize = 11.sp)
                    }
                    Text("₹${txn.amount.toInt()}", color = EmeraldDarkText, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun RiskVerdictScreen(
    result: RiskResult,
    language: AppLanguage,
    onReplayVoice: () -> Unit,
    onMarkPaid: () -> Unit,
    onOpenUpiApp: (String) -> Unit,
    onScanNext: () -> Unit
) {
    val accent = when (result.level) {
        RiskLevel.SAFE -> EmeraldAccent
        RiskLevel.CAUTION -> AmberWarn
        RiskLevel.HIGH -> CrimsonDanger
    }

    Column(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Navy Hero Verdict Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(NavyDeep, TealDeep)))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (result.level) {
                                    RiskLevel.SAFE -> "SAFE TO PAY"
                                    RiskLevel.CAUTION -> "CAUTION • VERIFY"
                                    RiskLevel.HIGH -> "SCAM RISK BLOCKED"
                                },
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = result.payload.payeeName.ifBlank { "Unknown Payee" },
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = result.payload.vpa.ifBlank { "Invalid VPA" },
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        GradientRiskGauge(score = result.finalScore, accent = accent)
                    }

                    result.payload.amount?.let {
                        Text("₹${"%.2f".format(it)}", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x44000000))
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TelemetryCell("Rule", "${result.ruleScore}")
                        TelemetryCell("TFLite", "${result.mlScorePercent}%")
                        TelemetryCell("Txn", "${result.txnAnomalyScore}")
                        TelemetryCell("Speed", "${result.latencyMs}ms")
                    }
                }
            }

            if (result.level != RiskLevel.SAFE) {
                Surface(
                    color = Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AmberWarn),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFB45309))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("पैसे येण्यासाठी PIN टाकू नका", color = Color(0xFF78350F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Never enter UPI PIN to receive money or verify KYC.", color = Color(0xFF92400E), fontSize = 11.sp)
                        }
                    }
                }
            }

            // Simple-Language Signals Card
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (result.level == RiskLevel.SAFE) "All Checks Passed" else "Risk Explained Simply",
                        color = TextInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (result.signals.isEmpty()) {
                        Text("• Verified bank handle & clean UPI request.", color = EmeraldDarkText, fontSize = 13.sp)
                    } else {
                        result.signals.forEach { sig ->
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sig.reasonFor(language), color = TextInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    if (language != AppLanguage.ENGLISH) {
                                        Text(sig.reasonEn, color = TextSecondary, fontSize = 11.sp)
                                    }
                                }
                                Surface(color = accent.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                                    Text("+${sig.points}", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onReplayVoice,
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderLight),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite, contentColor = TextInk)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Replay", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            if (result.payload.isValid) {
                OutlinedButton(
                    onClick = onMarkPaid,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite, contentColor = TextInk)
                ) {
                    Text("Log Paid", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                if (result.level != RiskLevel.HIGH) {
                    Button(
                        onClick = { onOpenUpiApp(result.payload.rawUri) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = NavyDeep)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Pay UPI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onScanNext,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = Color.White)
        ) {
            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Check Another Payment", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun GradientRiskGauge(score: Int, accent: Color) {
    Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 7.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)
            drawArc(Color(0x33FFFFFF), 140f, 260f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(accent, 140f, (score.coerceIn(0, 100) / 100f) * 260f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$score", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
            Text("/100", color = Color(0xFF94A3B8), fontSize = 9.sp)
        }
    }
}

@Composable
private fun TelemetryCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF94A3B8), fontSize = 10.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ScannerReticleOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val sweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "sweep"
    )
    Canvas(modifier = Modifier.size(210.dp)) {
        val stroke = 4.dp.toPx()
        val corner = 26.dp.toPx()
        val w = size.width
        val h = size.height
        drawLine(EmeraldAccent, Offset(0f, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(0f, 0f), Offset(0f, corner), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(w - corner, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(w, 0f), Offset(w, corner), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(0f, h - corner), Offset(0f, h), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(0f, h), Offset(corner, h), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(w - corner, h), Offset(w, h), stroke, StrokeCap.Round)
        drawLine(EmeraldAccent, Offset(w, h - corner), Offset(w, h), stroke, StrokeCap.Round)

        val yPos = 14.dp.toPx() + sweep * (h - 28.dp.toPx())
        drawLine(EmeraldAccent.copy(alpha = 0.85f), Offset(12.dp.toPx(), yPos), Offset(w - 12.dp.toPx(), yPos), 2.5.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun PayRakhsaBottomBar(activeTab: RakhsaTab, onSelectTab: (RakhsaTab) -> Unit) {
    Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Default.VerifiedUser, "Protect", activeTab == RakhsaTab.PROTECT) { onSelectTab(RakhsaTab.PROTECT) }
            BottomNavItem(Icons.Default.Bolt, "Simulate", activeTab == RakhsaTab.SIMULATE) { onSelectTab(RakhsaTab.SIMULATE) }
            BottomNavItem(Icons.Default.Notifications, "Alerts", activeTab == RakhsaTab.ALERTS) { onSelectTab(RakhsaTab.ALERTS) }
        }
    }
}

@Composable
private fun BottomNavItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) EmeraldAccent else TextSecondary
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, color = color, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}
