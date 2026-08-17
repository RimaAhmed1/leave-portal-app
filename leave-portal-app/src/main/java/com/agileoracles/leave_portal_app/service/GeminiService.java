package com.agileoracles.leave_portal_app.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private final Client client;
    private final String model;

    public GeminiService(
            @Value("${gemini.api-key}") String apiKey,
            @Value("${gemini.model}") String model) {

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();

        this.model = model;
    }


    public GeminiResult analyzeLeave(String documentText) {

        String prompt = """
                You are an HR leave document analyzer.

                Analyze the leave request document below.

                Extract these fields:

                1. Employee name
                2. Leave category
                3. Leave type
                4. Actual leave reason
                5. One matched keyword or short phrase FROM THE DOCUMENT
                   that best supports the leave classification
                6. Start date
                7. End date

                Allowed leave categories are ONLY:

                - Sick Leave
                - Annual Leave
                - Emergency Leave
                - Maternity Leave
                - Unpaid Leave
                - Other


                IMPORTANT RULES:

                - Do not invent information.
                - Use only information found in the document.
                - Leave category and leave type must use one
                  of the allowed categories above.
                - KEYWORD must NOT be the category name.
                - KEYWORD must be an actual word or short phrase
                  found in the document.

                Examples:

                If the document contains:
                "Acute upper respiratory tract infection"

                KEYWORD can be:
                respiratory tract infection

                If the document contains:
                "The patient was admitted to hospital"

                KEYWORD can be:
                hospital

                If the document contains:
                "Doctor recommended three days of rest"

                KEYWORD can be:
                doctor

                If the document contains:
                "Family vacation"

                KEYWORD can be:
                vacation

                Do NOT return:

                KEYWORD: Sick Leave
                KEYWORD: Annual Leave
                KEYWORD: Emergency Leave
                KEYWORD: Maternity Leave
                KEYWORD: Unpaid Leave

                because those are category names,
                not matched keywords.

                - If no suitable keyword exists,
                  return:

                  KEYWORD: Not available

                - Extract the actual reason from the document.
                - Keep the reason concise and meaningful.
                - If employee name is not available,
                  return Not available.
                - If a date is not available,
                  return Not available.
                - Return dates in YYYY-MM-DD format whenever possible.

                Return ONLY this exact format:

                EMPLOYEE_NAME: <employee name>
                CATEGORY: <category>
                LEAVE_TYPE: <leave type>
                KEYWORD: <actual word or phrase from document>
                REASON: <actual leave reason>
                START_DATE: <YYYY-MM-DD or Not available>
                END_DATE: <YYYY-MM-DD or Not available>


                Document:
                --------------------
                %s
                --------------------
                """.formatted(documentText);


        GenerateContentResponse response =
                client.models.generateContent(
                        model,
                        prompt,
                        null
                );


        String result =
                response.text();


        if (result == null
                || result.isBlank()) {

            throw new IllegalArgumentException(
                    "Gemini returned an empty response"
            );
        }


        return parseResult(result);
    }


    private GeminiResult parseResult(String result) {

        String employeeName =
                extractValue(
                        result,
                        "EMPLOYEE_NAME:"
                );


        String category =
                extractValue(
                        result,
                        "CATEGORY:"
                );


        String leaveType =
                extractValue(
                        result,
                        "LEAVE_TYPE:"
                );


        String keyword =
                extractValue(
                        result,
                        "KEYWORD:"
                );


        String reason =
                extractValue(
                        result,
                        "REASON:"
                );


        String startDate =
                extractValue(
                        result,
                        "START_DATE:"
                );


        String endDate =
                extractValue(
                        result,
                        "END_DATE:"
                );


        /*
         * Extra protection:
         * If Gemini returns the category itself
         * as the keyword, consider it unavailable.
         */
        if (isCategoryName(keyword)) {

            keyword =
                    "Not available";
        }


        return new GeminiResult(
                employeeName,
                category,
                leaveType,
                keyword,
                reason,
                startDate,
                endDate
        );
    }


    private String extractValue(
            String text,
            String field) {

        int start =
                text.indexOf(field);


        if (start == -1) {

            return "Not available";
        }


        start += field.length();


        int end =
                text.indexOf(
                        "\n",
                        start
                );


        if (end == -1) {

            end =
                    text.length();
        }


        String value =
                text.substring(
                                start,
                                end
                        )
                        .trim();


        if (value.isBlank()) {

            return "Not available";
        }


        return value;
    }


    private boolean isCategoryName(
            String value) {

        if (value == null) {

            return false;
        }


        String normalized =
                value
                        .trim()
                        .toLowerCase();


        return normalized.equals(
                "sick leave"
        )
                || normalized.equals(
                "annual leave"
        )
                || normalized.equals(
                "emergency leave"
        )
                || normalized.equals(
                "maternity leave"
        )
                || normalized.equals(
                "unpaid leave"
        )
                || normalized.equals(
                "other"
        );
    }


    public record GeminiResult(
            String employeeName,
            String category,
            String leaveType,
            String keyword,
            String reason,
            String startDate,
            String endDate
    ) {
    }
}