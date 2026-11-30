package com.example.project_ballin.owner.ownerUI

import android.R
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.hardware.biometrics.FallbackOption
import android.location.Location
import android.net.Uri
import android.util.Log
import android.widget.Button
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.content.MediaType.Companion.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.InternalComposeApi
import androidx.compose.runtime.currentCompositionContext
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.project_ballin.Campsite
import com.example.project_ballin.GeneralDatePicker
import com.example.project_ballin.reusableui.TopAppBar
import com.google.firebase.firestore.Blob
import java.nio.file.WatchEvent
import java.sql.Date
import kotlin.let
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import com.example.project_ballin.GoogleMapScreen
import com.example.project_ballin.QRCodeGenerator
import com.google.android.gms.maps.model.LatLng
import java.io.ByteArrayOutputStream
import kotlin.ByteArray
import kotlin.math.roundToInt

/**
 * The view class where owners can input campsite information to be turned into a campsite object
 * this Campsite will either create an entirely new site
 * or update an existing one depending on how the site was accessed.
 * */

class CampsiteInputScreen(){
    @SuppressLint("NotConstructor")
    @OptIn(ExperimentalUuidApi::class, InternalComposeApi::class)


    /**
     * The screen where the owner can input the details of a campsite.
     * This screen is used when a new campsite is being entered or when an existing
     * campsite is being updated.
     *
     * @param navController the navcontroller of the app
     * @param siteID a nullable integer that is not null if the campsite is being updated.
     * @param ownerID the UserID of the owner
     * @param getSite the function to return the site details depending on the site ID. Only gets called
     * if site is not null.
     * @param addSite the function that adds a campsite to the firestore
     * @param updateSite the function that updates a campsite in the firestore.
     *
     *
     * Sources Used (Organized for ease of reading):
     *
     * Images:
     *
     * Title: Blob
     * Last Updated: 2026-10-07 UTC
     * https://firebase.google.com/docs/reference/android/com/google/firebase/firestore/Blob#fromBytes%28byte[]%29
     *
     * Title: How to set bytes type to field in firestore
     * Inquirer: user13296045 (April 15, 2020)
     * Responder: Alex Mamo (April 16, 2020)
     * https://stackoverflow.com/questions/61230610/how-to-set-bytes-type-to-field-in-firestore
     *
     * Title: How to save bitmap to Firebase
     * Inquirer: wiki wi (Nov 30, 2016)
     * Responder: Haythem BEN AICHA (Nov 30, 2016)
     * https://stackoverflow.com/questions/40885860/how-to-save-bitmap-to-firebase
     *
     * Title: Android Studio | Side Rotation Problem and Solution of Photo Taken from the Camera | Image Rotation
     * Poster: Sercan CETIN
     * Date: Mar 7, 2024
     * https://www.youtube.com/watch?v=h0W8xIgOXSE
     *
     * Title: Building an Image Upload App Using Kotlin, Jetpack Compose, and Firebase Storage
     * Author: Ender K https://medium.com/@enkosolutionsdeveloper
     * Date: Dec 4, 2025
     * https://medium.com/@enkosolutionsdeveloper/building-an-image-upload-app-using-kotlin-jetpack-compose-and-firebase-storage-bfa262c195ac
     *
     * Title: Embedded photo picker
     * Author: Android
     * Last updated: 2026-10-28
     * https://developer.android.com/training/data-storage/shared/photo-picker/embedded
     *
     * Title: Android URIs Explained: A Beginner’s Guide
     * Author: Niteshkrjhag https://medium.com/@niteshkrjhag
     * Date: Apr 26, 2025
     * https://medium.com/@niteshkrjhag/android-uris-explained-a-beginners-guide-18248fa83a74
     *
     * https://developer.android.com/reference/java/io/BufferedReader#read(char[],%20int,%20int)
     * https://stackoverflow.com/questions/10296734/image-uri-to-bytesarray
     * https://developer.android.com/reference/android/content/ContentResolver#public-methods
     * https://developer.android.com/reference/android/content/ContentProvider
     * https://stackoverflow.com/questions/8741880/why-cant-i-create-a-content-resolver
     * https://developer.android.com/reference/android/content/Context#Context()
     * https://stackoverflow.com/questions/58743541/how-to-get-context-in-jetpack-compose
     * https://stackoverflow.com/questions/67223734/how-to-convert-byte-array-to-image-kotlin
     * https://stackoverflow.com/questions/69689168/how-can-i-display-a-bitmap-in-compose-image
     *
     * Maps:
     *
     * Title: Getting started with Google Maps Platform
     * From: Google Maps Platform
     * https://developers.google.com/maps/get-started#console_1
     *
     * Title: Add a map to your Android app (Kotlin with Compose)
     * From: Google Maps Platform
     * https://developers.google.com/codelabs/maps-platform/maps-platform-101-compose#1
     *
     * Title: LatLng
     * From: Google Maps Platform
     * https://developers.google.com/maps/documentation/android-sdk/reference/com/google/android/libraries/maps/model/LatLng
     *
     * Title: Maps Compose Library
     * From: Google Maps Platform
     * https://developers.google.com/maps/documentation/android-sdk/maps-compose
     *
     * Title: Convert String To LatLng
     * Inquirer: Makoto (Dec 3, 2014)
     * Responder: Display Name (Dec 3, 2014)
     * https://stackoverflow.com/questions/27261670/convert-string-to-latlng
     *
     *
     * */


    @Composable
    fun CampsiteInputScreen(
        navController: NavController, oldSite: Campsite?, ownerID: String,
        addSite: (Campsite) -> Unit,
        updateSite: (oldSite: Campsite, newSite: Campsite) -> Unit
    ) {
        TopAppBar(
            navController,
            "Input Campsite Details"
        ) {
            //initializing input variables (there's a lot of them)
            var campName by remember { mutableStateOf("") }
            var campNumLocation by remember { mutableStateOf<LatLng>(LatLng(0.0,0.0)) }
            var campLocation by remember { mutableStateOf("") }
            var campTags = remember { mutableStateListOf<String>() }
            var tagToAdd by remember { mutableStateOf("") }
            var campPrice by remember { mutableStateOf("") } //This will be changed to float.
            var campRules by remember { mutableStateOf("") }
            var campDesc by remember { mutableStateOf("") }
            var campOccupancy by remember { mutableStateOf("") } //This will be changed to an int
            var campByteArray = remember { mutableStateListOf<Blob>() }
            val campAvailableDates = remember { mutableStateListOf<Long>() }
            var copied by remember { mutableStateOf(0) }

            var showDatePicker by remember { mutableStateOf(false) }
            var addDate by remember { mutableStateOf(true) }

            var mapMoving by remember { mutableStateOf(false) }
            var locationInput by remember { mutableStateOf(false) }

            val datePicker = GeneralDatePicker()
            val map = GoogleMapScreen()
            val qrGenerator = QRCodeGenerator()


            val context: Context = LocalContext.current




            val pickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                uri?.let {
                    fun rotateImage(bitmap: Bitmap, degrees: Float): Bitmap{
                        val matrix = Matrix()
                        Log.d("Images", "PostRotate")
                        matrix.postRotate(degrees)
                        Log.d("Images", "Creating rotated bitmap")
                        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix,true)
                    }
                    fun openURIAndRotatePhoto(uri: Uri): Bitmap {
                        val inputStream = context.contentResolver.openInputStream(uri)
                        val useInput = inputStream.use { it!!.buffered().readBytes() }
                        val initbitmap = BitmapFactory.decodeByteArray(useInput, 0, useInput.size)
                        val bitmap = resizePhoto(initbitmap)
                        val eiInput = context.contentResolver.openInputStream(uri)
                        val ei = ExifInterface(eiInput!!)
                        val rotation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)


                        if(rotation == ExifInterface.ORIENTATION_ROTATE_90){
                            Log.d("Images", "Rotate 90")
                            return rotateImage(bitmap, 90f)
                        }
                        else if(rotation == ExifInterface.ORIENTATION_ROTATE_180){
                            Log.d("Images", "Rotate 90")
                            return rotateImage(bitmap, 180f)
                        }
                        else if(rotation == ExifInterface.ORIENTATION_ROTATE_270){
                            Log.d("Images", "Rotate 90")
                            return rotateImage(bitmap, 270f)
                        }
                        Log.d("Images", "NoRotation")
                        return bitmap
                    }

                    val bitmap = openURIAndRotatePhoto(uri)
                    Log.d("Images", "Have Image")
                    //resize photo
                    val baos = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
                    val newByteArray = baos.toByteArray()
                    campByteArray.add(Blob.fromBytes(newByteArray))
                }
            }




            //the old campsite (if we are updating) null if this is a new site.
            if (oldSite != null && copied == 0) {
                locationInput = true
                Log.d("campsite", "There is an old site")
                campName = oldSite.name
                campPrice = oldSite.price.toString()
                oldSite.tags.forEach { tag -> campTags.add(tag) }
                campRules = oldSite.rules
                campDesc = oldSite.description
                campOccupancy = oldSite.occupancy.toString()
                oldSite.images.forEach { byteArray -> campByteArray.add(byteArray) }
                oldSite.availability.forEach { date -> campAvailableDates.add(date) }
                campNumLocation = LatLng(oldSite.lat, oldSite.lon)
                campLocation = oldSite.locationName
                //oldSite.images.forEach { image -> campByteArray.add(image) }
                Log.d("Site", "Restored")
                copied = 1
            }



            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState(), enabled = !mapMoving),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    //Camp Name Box
                    OutlinedTextField(
                        value = campName,
                        onValueChange = { campName = it },
                        label = { Text("Site Name") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("campName")
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    //Price Box
                    OutlinedTextField(
                        value = campPrice,
                        onValueChange = { campPrice = it },
                        label = { Text("Price Per Night") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("campPrice"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                //Rules Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = campRules,
                        onValueChange = { campRules = it },
                        label = { Text("Rules & Cancellation Policy") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("campRules")
                    )
                }

                //Description box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = campDesc,
                        onValueChange = { campDesc = it },
                        label = { Text("Camp Description") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("campDesc")
                    )
                }

                //Tags Addition

                campTags.forEach { tag -> TagRow(tag, onDelete = { campTags.remove(tag) }) }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = tagToAdd,
                        onValueChange = { tagToAdd = it },
                        label = { Text("Tag") },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("tagInput")
                    )
                    Button(
                        onClick = {
                            if (tagToAdd.isNotBlank()) {
                                campTags.add(tagToAdd)
                                tagToAdd = ""
                            }
                        },
                        modifier = Modifier
                            .padding(16.dp)
                            .testTag("addTag")
                    ) {
                        Text("Add Tag")
                    }

                }

                //OCCUPANCY
                Row(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = campOccupancy,
                        onValueChange = { campOccupancy = it },
                        label = { Text("Occupancy") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("campOccupancy")
                            .fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                }

                //AVAILABLE DATES

                if (showDatePicker) {
                    datePicker.DatePick(
                        campAvailableDates,
                        onDismiss = { showDatePicker = false },
                        onSelect = {

                            if (addDate) {

                                it.forEach { date ->
                                    if (date !in campAvailableDates) {
                                        campAvailableDates.add(date)
                                    }
                                }
                            } else {
                                it.forEach { date ->
                                    if (date in campAvailableDates) {
                                        campAvailableDates.remove(date)
                                    }
                                }
                            }
                        },
                        adding = addDate
                    )

                }


                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            addDate = true
                            showDatePicker = true
                        },
                        modifier = Modifier.testTag("addDateButton")
                    ) {
                        Text("Add Availability")
                    }
                    Button(
                        onClick = {
                            addDate = false
                            showDatePicker = true
                        },
                        modifier = Modifier.testTag("removeDateButton")
                    ) {
                        Text("Remove Availability")
                    }
                }


                //LOCATION

                Box(modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .height(500.dp)){
                    map.GoogleMapScreen(
                        campNumLocation, true,
                        onNewLocation = {
                            campNumLocation = it
                            locationInput = true
                        },
                        onMoving = {mapMoving = it}
                    )
                }


                Row(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = campLocation,
                        onValueChange = { campLocation = it },
                        label = { Text("Location Name") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("campLocName")
                            .fillMaxWidth()
                            .imePadding()
                    )
                }

                //IMAGE DISPLAY

                if (campByteArray.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        campByteArray.forEach { image ->
                            ImageRow(
                                Blob.fromBytes(image.toBytes()),
                                onDelete = {
                                    campByteArray.remove(it)
                                    if (campByteArray.isEmpty()) {
                                        campByteArray = mutableStateListOf<Blob>()
                                    }

                                })
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Click images to remove them.")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { pickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Promo Image")
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (oldSite == null) {
                        Button(
                            onClick = {

                                if (campName.isNotBlank() &&
                                    campDesc.isNotBlank() &&
                                    campOccupancy.isNotBlank() &&
                                    campPrice.isNotBlank() &&
                                    campRules.isNotBlank()

                                ) {
                                    //must assert numbers in price and occupancy
                                    val campID = Uuid.random().toString()
                                    addSite(
                                        Campsite(
                                            name = campName,
                                            lat = campNumLocation.latitude,
                                            lon = campNumLocation.longitude,
                                            ID = campID,
                                            ownerID = ownerID,
                                            price = campPrice.toFloat(),
                                            rating = null,
                                            tags = campTags,
                                            rules = campRules,
                                            description = campDesc,
                                            occupancy = campOccupancy.toFloat().roundToInt(),
                                            images = campByteArray,
                                            //Campsite needs other elements based on what is commented out in campsite object
                                            locationName = campLocation,
                                            availability = campAvailableDates,
                                            qrCode = qrGenerator.encodeQRBlobFromString(campID)
                                        )
                                    )
                                    Log.d("Navigation", "Adding campsite and returning to list")
                                }

                            },
                            modifier = Modifier.testTag("addSiteButton")
                        ) {
                            Text("Add Campsite")
                        }
                    } else if (oldSite != null) {
                        Button(
                            onClick = {
                                if (campName.isNotBlank() &&
                                    campDesc.isNotBlank() &&
                                    campOccupancy.isNotBlank() &&
                                    campPrice.isNotBlank() &&
                                    campRules.isNotBlank()
                                ) {
                                    updateSite(
                                        oldSite, Campsite(
                                            //location = location,
                                            name = campName,
                                            ID = oldSite.ID,
                                            lat = campNumLocation.latitude,
                                            lon = campNumLocation.longitude,
                                            ownerID = oldSite.ownerID,
                                            price = campPrice.toFloat(),
                                            rating = oldSite.rating,
                                            tags = campTags,
                                            rules = campRules,
                                            description = campDesc,
                                            occupancy = campOccupancy.toInt(),
                                            images = campByteArray,
                                            locationName = campLocation,
                                            availability = campAvailableDates,
                                            qrCode = oldSite.qrCode
                                        )
                                    )
                                    Log.d(
                                        "Navigation",
                                        "Updating campsite and returning to campsite details"
                                    )
                                }


                            },
                            modifier = Modifier.testTag("updateSiteButton")
                        ) {
                            Text("Update Campsite")
                        }
                    }
                }


            }
        }
    }

    @OptIn(InternalComposeApi::class)


    /**
     * The composable collumns that show the uploaded campsite images.
     *
     * @param image a blob dataclass of the image being shown
     * @param onDelete the function that tells the composable what to delete
     *
     *
     * */

    @Composable
    fun ImageRow(image: Blob, onDelete: (Blob) -> Unit) {
        val imageBytes: ByteArray = image.toBytes()
        val bitmap: Bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        Column(
            modifier = Modifier
                .padding(6.dp)
                .clickable(onClick = { onDelete(image) })
        ) {
            Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Camp Promo Image")
        }

    }


    /**
     * A composable row that shows which tags the Campsite currently has.
     * Each tag can be individually deleted by a button next to it.
     *
     * @param tag the String holding the tag name. Tags are mostly created and defined by the owners
     * @param onDelete the function that tells the composable what tag to delete.
     * */
    @Composable
    fun TagRow(tag: String, onDelete: (String) -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(tag)
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = { onDelete(tag) },
                modifier = Modifier.testTag("removeTag")
            ) {
                Text("x")
            }
        }

    }

    /**
     * Simple function that compresses images to a reasonable size (Because it looks terrible otherwise.)
     *
     * Title: Resize the image programmatically using kotlin in Android
     * Author: Tausif Uddin Ahmed
     * Written: October 23, 2020
     * https://tausif11235.medium.com/resize-the-image-programmatically-using-kotlin-in-android-7b8cd7928e0c
     *
     *
     * */

    fun resizePhoto(bitmap: Bitmap): Bitmap {
        val w = bitmap.width.toFloat()
        Log.d("Bitmap W", w.toString())
        val h = bitmap.height.toFloat()
        Log.d("Bitmap H", h.toString())
        val ratio: Float = w / h
        val W = 400 //HARDCODE VALUE THAT WORKS
        val H = W * ratio
        return bitmap.scale(W, H.toInt(), false)
    }



}