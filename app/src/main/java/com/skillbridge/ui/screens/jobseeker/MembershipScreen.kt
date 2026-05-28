package com.skillbridge.ui.screens.jobseeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skillbridge.ui.components.GradientButton
import com.skillbridge.ui.components.SkillBridgeTopBar
import com.skillbridge.ui.components.StatusBadge
import com.skillbridge.ui.theme.*

@Composable
fun MembershipScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            SkillBridgeTopBar(
                title = "SkillBridge Premium",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Unlock Your Full Potential",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Get access to premium career resources, priority applications, and advanced profile optimization tools.",
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            MembershipPlanCard(
                name = "Premium",
                price = "$9.99/mo",
                features = listOf(
                    "All Professional CV Templates",
                    "Expert Cover Letter Samples",
                    "LinkedIn Optimization Guides",
                    "Unlimited Mock Interview Prep",
                    "Priority Application Support"
                ),
                isPopular = true
            )

            MembershipPlanCard(
                name = "Platinum",
                price = "$19.99/mo",
                features = listOf(
                    "Everything in Premium",
                    "1-on-1 Career Coaching session",
                    "Direct Messaging to Recruiters",
                    "Exclusive Industry Reports",
                    "Verified Profile Badge"
                ),
                isPopular = false
            )
        }
    }
}

@Composable
fun MembershipPlanCard(
    name: String,
    price: String,
    features: List<String>,
    isPopular: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = if (isPopular) androidx.compose.foundation.BorderStroke(2.dp, PrimaryBlue) else null
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(text = price, color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                if (isPopular) {
                    StatusBadge(status = "Most Popular")
                }
            }

            HorizontalDivider(color = DarkSurfaceVariant)

            features.forEach { feature ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SecondaryTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = feature, color = TextSecondary, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            GradientButton(
                text = "Upgrade to $name",
                onClick = { /* Handle Payment/Upgrade */ }
            )
        }
    }
}
