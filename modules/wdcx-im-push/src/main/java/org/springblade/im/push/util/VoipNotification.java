package org.springblade.im.push.util;

import cn.jpush.api.push.model.notification.PlatformNotification;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.Map;

/**
 * Voip
 *
 * @author Tyd
 * @date 2020/09/27 18:04
 */
public class VoipNotification extends PlatformNotification {

    public static final String NOTIFICATION_VOIP = "voip";

    private static final String TITLE = "title";

    private String title;

    private Map<String, String> extras;

    private VoipNotification(Object alert, String title,
                                 Map<String, String> extras,
                                 Map<String, Number> numberExtras,
                                 Map<String, Boolean> booleanExtras,
                                 Map<String, JsonObject> jsonExtras,
                                 Map<String, JsonPrimitive> customData) {
        super(alert, extras, numberExtras, booleanExtras, jsonExtras, customData);
        this.extras = extras;
        this.title = title;
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    @Override
    public String getPlatform() {
        return NOTIFICATION_VOIP;
    }

    @Override
    public JsonElement toJSON() {
        JsonObject json = new JsonObject();
        if (null != extras) {
            String value = null;
            for (String key : extras.keySet()) {
                value = extras.get(key);
                if (null != value) {
                    json.add(key, new JsonPrimitive(value));
                }
            }
        }

        if (null != title) {
            json.add(TITLE, new JsonPrimitive(title));
        }

        return json;
    }

    public static class Builder extends PlatformNotification.Builder<VoipNotification, Builder> {

        private Map<String, String> extras;

        private String title;

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public Builder setAlert(Object alert) {
            return null;
        }

        public Builder setTitle(String title) {
            this.title = title;
            return this;
        }

        public Builder setExtras(Map<String, String> extras) {
            this.extras = extras;
            return this;
        }

        @Override
        public VoipNotification build() {
            return new VoipNotification(null, title, extras, numberExtrasBuilder, booleanExtrasBuilder, jsonExtrasBuilder, super.customData);
        }

    }
}
