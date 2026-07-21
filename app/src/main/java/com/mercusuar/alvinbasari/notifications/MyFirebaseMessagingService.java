package com.mercusuar.alvinbasari.notifications;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.mercusuar.alvinbasari.MenuProgram;
import com.mercusuar.alvinbasari.R;
import com.mercusuar.alvinbasari.network.RecipeApiService;
import com.mercusuar.alvinbasari.network.RetrofitClient;
import com.mercusuar.alvinbasari.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MyFirebaseMsgService";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // Handle FCM messages here.
        Log.d(TAG, "From: " + remoteMessage.getFrom());

        String title = "Notifikasi";
        String body = "";
        String type = "general";

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
            Log.d(TAG, "Message Notification Body: " + body);
        }

        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0) {
            Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            if (remoteMessage.getData().containsKey("type")) {
                type = remoteMessage.getData().get("type");
            }
            // Logic to support data-only messages if needed, overriding title/body
             if (title.equals("Notifikasi") && remoteMessage.getData().containsKey("title")) {
                 title = remoteMessage.getData().get("title");
             }
             if (body.isEmpty() && remoteMessage.getData().containsKey("body")) {
                 body = remoteMessage.getData().get("body");
             }
        }
        
        if (!body.isEmpty()) {
            sendNotification(title, body, type);
        }
    }

    @Override
    public void onNewToken(@NonNull String token) {
        Log.d(TAG, "Refreshed token: " + token);

        // If you want to send messages to this application instance or
        // manage this apps subscriptions on the server side, send the
        // FCM registration token to your app server.
        sendRegistrationToServer(token);
    }

    private void sendRegistrationToServer(String token) {
        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) return; // Don't send if not logged in

        String userId = String.valueOf(sessionManager.getUserId());
        String authToken = "Bearer " + sessionManager.getAuthToken();
        
        RecipeApiService apiService = RetrofitClient.getRecipeApiService();
        // Assuming you will create this endpoint in RecipeApiService
         apiService.updateFcmToken(authToken, userId, token).enqueue(new Callback<Void>() {
             @Override
             public void onResponse(Call<Void> call, Response<Void> response) {
                 if (response.isSuccessful()) {
                     Log.d(TAG, "Token updated on server");
                 } else {
                     Log.e(TAG, "Failed to update token on server");
                 }
             }

             @Override
             public void onFailure(Call<Void> call, Throwable t) {
                 Log.e(TAG, "Error updating token", t);
             }
         });
    }

    private void sendNotification(String title, String messageBody, String type) {
        Intent intent;
        if ("recipe_status".equals(type)) {
            intent = new Intent(this, com.mercusuar.alvinbasari.recipe.MyRecipeSubmissionsActivity.class);
        } else if ("lawsuit_verified".equals(type) || "lawsuit_rejected".equals(type)) {
            intent = new Intent(this, com.mercusuar.alvinbasari.lawsuit.LawsuitActivity.class); // Or LawsuitMenuFragment logic
        } else {
             intent = new Intent(this, MenuProgram.class);
        }
        
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0 /* Request code */, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String channelId = getString(R.string.default_notification_channel_id);
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(R.drawable.ic_surat_gugatan) // Or your app logo
                        .setContentTitle(title)
                        .setContentText(messageBody)
                        .setStyle(new NotificationCompat.BigTextStyle().bigText(messageBody))
                        .setAutoCancel(true)
                        .setSound(defaultSoundUri)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        // Since android Oreo notification channel is needed.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId,
                    "General Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("General app notifications");
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify((int) System.currentTimeMillis(), notificationBuilder.build());
    }
}
