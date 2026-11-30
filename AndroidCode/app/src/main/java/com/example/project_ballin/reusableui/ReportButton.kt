package com.example.project_ballin.reusableui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

class GeneralReportButton {

    /**
     * A button that allows the user to report
     * something, that will go to admin users to review.
     *
     * @param subjectReport the subject of the report
     * @param clickedID the ID of the clicked item that is being reported
     * @param navController the navController Object
     * @param label the text on the button, e.g. "Report Owner"
     * @param testTag the button's tag for UI testing
     */
    @Composable
    fun ReportButton(
        subjectReport: String,
        clickedID: String,
        navController: NavController,
        label: String = "Report",
        testTag: String = "reportButton",
        modifier: Modifier
    ) {
        Button(
            onClick = {
                navController.navigate(
                    "UserReportScreen/${subjectReport}/${clickedID}"
                )
            },
            modifier = modifier
                .testTag(testTag),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ){
            Text(label)
        }
    }

    /**
     * A small flag icon that allows the user to report something,
     * for tight spots like the top bar. Goes to the same report screen as ReportButton.
     *
     * @param subjectReport the subject of the report
     * @param clickedID the ID of the clicked item that is being reported
     * @param navController the navController Object
     * @param testTag the button's tag for UI testing
     */
    @Composable
    fun ReportIconButton(
        subjectReport: String,
        clickedID: String,
        navController: NavController,
        testTag: String = "reportIconButton"
    ) {
        IconButton(
            onClick = {
                navController.navigate(
                    "UserReportScreen/${subjectReport}/${clickedID}"
                )
            },
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Outlined.Flag,
                contentDescription = "Report",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}