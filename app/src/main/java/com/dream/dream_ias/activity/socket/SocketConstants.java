package com.dream.dream_ias.activity.socket;

public class SocketConstants {
    /*http://3.234.89.113:4000/room_join*/
//    public static final String SOCKET_URI3 = "http://65.0.2.208:3400";//production2

//    public static final String SOCKET_URI3 = "https://dreamaspirantbackend.onrender.com";//development
    public static final String SOCKET_URI3 = "https://dreamaspirantbackend.onrender.com";//development
    public static final String EVENT_ROOM_JOIN = "room_joined";
    public static final String EVENT_ROOM_LEAVE = "room_leave";
    public static final String EVENT_MESSAGE = "new-message";
    public static final String ROOM_ID = "roomId";
    public static final String CONTEST_ID = "contestId";
    public static final String TEST_ID = "testId";
    public static final String USER_ID = "userId";
    public static final String QUESTION_ID = "questionId";
    public static final String START_CONTEST_RESULTS = "start_contest_result";
    public static final String TYPE = "type";
    public static final String IMAGE_EXIST = "image_exist";
    public static final String VIDEO_EXIST = "video_exist";
    public static final String FILE_EXIST = "file_exist";
    public static final String MESSAGE = "message";
    public static final String MESSAGE_ID = "message_id";
    public static final String CREATED_AT = "createdAt";
    public static final String PROFILE_PIC = "profile_pic";
    public static final String USER_NAME = "username";
    public static final String MSGTYPE = "msgType";
    public static final String CHATTYPE = "chatType";
    public static final String LAST_SEEN = "last_seen";
    public static final String IS_GROUP = "is_group";
    public static final int STATUS_SUCCESS = 200;
    public static final int STATUS_UNAUTHORIZED = 401;
    public static final int STATUS_FAILURE = 400;
    public static final int STATUS_SERVER_ERROR = 500;
    public static final String DATE_FORMAT_DMY = "day_month_year";
    public static final String DATE_FORMAT_YMD = "year_month_day";
    public static final String TIME_FORMAT_24 = "format_24";
    public static final String TIME_FORMAT_12 = "format_12";
    public static final String SEND_PHOTO = "send_photo";

    public static final String SEND_VIDEO = "send_video";
    public static final String VIDEO_PATH = "video_path";
    public static final String IMAGE_PATH = "image_path";

}
