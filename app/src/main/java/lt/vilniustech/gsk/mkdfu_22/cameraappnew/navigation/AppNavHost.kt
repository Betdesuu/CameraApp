package lt.vilniustech.gsk.mkdfu_22.cameraappnew.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens.CameraScreen
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens.CameraPreviewScreen
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens.ConfirmScreen
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens.EditorScreen
import lt.vilniustech.gsk.mkdfu_22.cameraappnew.screens.PhotoHistoryScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {

    NavHost(
        navController = navController,
        startDestination = "camera"
    ) {

        // -------------------------
        // CAMERA MENU SCREEN
        // -------------------------
        composable("camera") {
            CameraScreen(
                onOpenCamera = {
                    navController.navigate("camera_preview")
                },
                onOpenGallery = {
                    navController.navigate("photo_history")                }
            )
        }

        // -------------------------
        // CAMERA PREVIEW SCREEN
        // -------------------------
        composable("camera_preview") {
            CameraPreviewScreen(
                onPhotoCaptured = { uri ->
                    navController.navigate("confirm?uri=$uri")
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // -------------------------
        // CONFIRM PHOTO SCREEN
        // -------------------------
        composable(
            route = "confirm?uri={uri}"
        ) { backStackEntry ->

            val uriString = backStackEntry.arguments?.getString("uri")
            val uri = Uri.parse(uriString)

            ConfirmScreen(
                photoUri = uri,
                onRetake = {
                    navController.popBackStack()
                },
                onEdit = {
                    navController.navigate("editor?uri=$uri")
                }
            )
        }

        // -------------------------
        // PHOTO EDITOR SCREEN
        // -------------------------
        composable("editor?uri={uri}") { backStackEntry ->
            val uriString = backStackEntry.arguments?.getString("uri")
            val uri = Uri.parse(uriString)

            EditorScreen(
                photoUri = uri,
                onBack = { navController.popBackStack() },
                onSave = {
                    navController.navigate("photo_history")                }
            )
        }
        // -------------------------
        // PHOTO HISTORY SCREEN
        // -------------------------
        composable("photo_history") {
            PhotoHistoryScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }



    }
}
