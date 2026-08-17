package com.agileoracles.leave_portal_app.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LeaveCategorizationService {

    private final Map<String, String>
            keywords =
            new LinkedHashMap<>();

    public LeaveCategorizationService() {

        keywords.put(
                "doctor",
                "Sick Leave"
        );

        keywords.put(
                "hospital",
                "Sick Leave"
        );

        keywords.put(
                "fever",
                "Sick Leave"
        );

        keywords.put(
                "surgery",
                "Sick Leave"
        );

        keywords.put(
                "medical",
                "Sick Leave"
        );

        keywords.put(
                "vacation",
                "Annual Leave"
        );

        keywords.put(
                "holiday",
                "Annual Leave"
        );

        keywords.put(
                "family",
                "Annual Leave"
        );

        keywords.put(
                "annual",
                "Annual Leave"
        );

        keywords.put(
                "emergency",
                "Emergency Leave"
        );

        keywords.put(
                "urgent",
                "Emergency Leave"
        );

        keywords.put(
                "maternity",
                "Maternity Leave"
        );

        keywords.put(
                "childbirth",
                "Maternity Leave"
        );

        keywords.put(
                "unpaid",
                "Unpaid Leave"
        );
    }

    public String categorize(
            String text) {

        if (text == null
                || text.isBlank()) {

            return "Other";
        }

        String normalized =
                text.toLowerCase();

        for (Map.Entry<String, String>
                entry :
                keywords.entrySet()) {

            if (normalized.contains(
                    entry.getKey())) {

                return entry.getValue();
            }
        }

        return "Other";
    }

    public String findKeyword(
            String text) {

        if (text == null
                || text.isBlank()) {

            return "No keyword found";
        }

        String normalized =
                text.toLowerCase();

        for (String keyword :
                keywords.keySet()) {

            if (normalized.contains(
                    keyword)) {

                return keyword;
            }
        }

        return "No keyword found";
    }
}