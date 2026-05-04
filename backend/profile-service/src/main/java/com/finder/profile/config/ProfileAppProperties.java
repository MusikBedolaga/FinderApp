package com.finder.profile.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finder.profile")
public class ProfileAppProperties {

    private String userRegisteredTopic = "user.registered";
    private String profileUpdatedTopic = "profile.updated";

    public String getUserRegisteredTopic() {
        return userRegisteredTopic;
    }

    public void setUserRegisteredTopic(String userRegisteredTopic) {
        this.userRegisteredTopic = userRegisteredTopic;
    }

    public String getProfileUpdatedTopic() {
        return profileUpdatedTopic;
    }

    public void setProfileUpdatedTopic(String profileUpdatedTopic) {
        this.profileUpdatedTopic = profileUpdatedTopic;
    }
}
