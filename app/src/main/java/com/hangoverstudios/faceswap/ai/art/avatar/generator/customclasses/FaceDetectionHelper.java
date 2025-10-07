package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.InAppGalleryActivity;

import java.util.ArrayList;
import java.util.List;

public class FaceDetectionHelper {

    private static final String TAG = "FaceDetectionHelper";

    public static void detectFaces(Context context, Bitmap bitmap, SingleFace singleFaceCallback, FaceDetectionCallback callback) {


        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .build();

        FaceDetector detector = FaceDetection.getClient(options);
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        detector.process(image)
                .addOnSuccessListener(faces -> {


                    if (faces.isEmpty()) {

                        FirebaseAnalytics mFirebaseAnayticsG = FirebaseAnalytics.getInstance(context);
                        mFirebaseAnayticsG.logEvent(AnalyticsConstants.no_face_found_view, null);

                        String quote = context.getString(R.string.no_face_found);
                        String quoteDes = context.getString(R.string.please_upload_an_image_with_a_face);
                        FaceCasesWarningDialog faceCasesWarningDialog = new FaceCasesWarningDialog(context, quote, quoteDes);
                        faceCasesWarningDialog.showFaceDialog();
                        return;
                    }

                    List<Face> filteredFaces = new ArrayList<>();

                    if (context != null && context instanceof InAppGalleryActivity) {
                        for (Face face : faces) {
                            Rect boundingBox = face.getBoundingBox();
                            int width = boundingBox.width();
                            int height = boundingBox.height();
                            if (width > 50 && height > 50) {
                                filteredFaces.add(face);
                            }
                        }
                    } else {
                        filteredFaces.addAll(faces);
                    }


                    filteredFaces.sort((face1, face2) -> Integer.compare(face1.getBoundingBox().left, face2.getBoundingBox().left));


                    if (filteredFaces.isEmpty()) {
                        // All faces are too small
                        String quote = null;
                        if (context != null) {
                            quote = context.getString(R.string.face_is_too_small);
                        }
                        String quoteDesc = null;
                        if (context != null) {
                            quoteDesc = context.getString(R.string.please_upload_an_photo_with_a_clear_face_for_best_results_provide_a_close_up_with_a_close_face);
                        }
                        FaceCasesWarningDialog faceCasesWarningDialog = new FaceCasesWarningDialog(context, quote, quoteDesc);
                        faceCasesWarningDialog.showFaceDialog();
                    } else if (filteredFaces.size() == 1) {
                        Face firstFace = filteredFaces.get(0);
                        Rect boundingBox = firstFace.getBoundingBox();
                        int left = Math.max(boundingBox.left - 30, 0);
                        int top = Math.max(boundingBox.top - 50, 0);
                        int right = Math.min(boundingBox.right + 30, bitmap.getWidth());
                        int bottom = Math.min(boundingBox.bottom + 40, bitmap.getHeight());
                        // Calculate the width and height with padding
                        int width = right - left;
                        int height = bottom - top;

                        // Crop the face from the original bitmap with padding
                        Bitmap faceBitmap = Bitmap.createBitmap(bitmap, left, top, width, height);
                        FaceBitmapSaver.saveBitmap(faceBitmap, 0, context);
                        Log.d(TAG, "got single face : ");
                        singleFaceCallback.isFaceDetected(true);
                    } else if (filteredFaces.size() >= 5) {
                        String quote = null;
                        if (context != null) {
                            quote = context.getString(R.string.more_people_in_image);
                        }
                        String quoteDes = null;
                        if (context != null) {
                            quoteDes = context.getString(R.string.this_image_exceeds_the_limit_of_4_faces_please_upload_a_photo_with_4_people_or_fewer);
                        }
                        FaceCasesWarningDialog faceCasesWarningDialog = new FaceCasesWarningDialog(context, quote, quoteDes);
                        faceCasesWarningDialog.showFaceDialog();
                    } else {
                        callback.onFacesDetected(filteredFaces);
                    }


                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, context.getString(R.string.face_detection_failed), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Face detection failed", e);
                });
    }


    public interface FaceDetectionCallback {
        void onFacesDetected(List<Face> faces);
    }

    public interface SingleFace {
        void isFaceDetected(boolean t);
    }


}
