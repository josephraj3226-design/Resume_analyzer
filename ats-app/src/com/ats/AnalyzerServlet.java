package com.ats;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.json.JSONObject;

public class AnalyzerServlet extends HttpServlet {
    // UPDATED: Using a 2026-current model for better reliability
    private static final String API_KEY = "AIzaSyBlV5jiFiqjN0fG1FnOgoA3dTx7apE8sc4";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String company = request.getParameter("company");
        String jd = request.getParameter("jd");
        String resume = request.getParameter("resume");

        String promptText = "Act as an ATS system. Analyze this resume for " + company + 
                            " based on this JD: " + jd + ". Resume: " + resume + 
                            ". Provide an ATS Score (0-100), detailed improvements, and the full text of an improved resume.";

        // ESCAPING JSON: Added safety settings to prevent content blocking
        String jsonBody = "{"
            + "\"contents\": [{\"parts\":[{\"text\": \"" + promptText.replace("\"", "\\\"").replace("\n", " ") + "\"}]}], "
            + "\"safetySettings\": ["
            + "  {\"category\": \"HARM_CATEGORY_HARASSMENT\", \"threshold\": \"BLOCK_NONE\"},"
            + "  {\"category\": \"HARM_CATEGORY_HATE_SPEECH\", \"threshold\": \"BLOCK_NONE\"},"
            + "  {\"category\": \"HARM_CATEGORY_SEXUALLY_EXPLICIT\", \"threshold\": \"BLOCK_NONE\"},"
            + "  {\"category\": \"HARM_CATEGORY_DANGEROUS_CONTENT\", \"threshold\": \"BLOCK_NONE\"}"
            + "]}";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(jsonBody))
                .build();

        try {
            HttpResponse<String> apiResponse = client.send(apiRequest, BodyHandlers.ofString());
            String body = apiResponse.body();
            JSONObject jo = new JSONObject(body);

            // CHECK: Does candidates actually exist?
            if (jo.has("candidates")) {
                String aiText = jo.getJSONArray("candidates")
                                  .getJSONObject(0)
                                  .getJSONObject("content")
                                  .getJSONArray("parts")
                                  .getJSONObject(0)
                                  .getString("text");

                HttpSession session = request.getSession();
                session.setAttribute("lastAnalysis", aiText);
                request.setAttribute("analysis", aiText);
                request.getRequestDispatcher("result.jsp").forward(request, response);
            } else {
                // If it fails, show the raw error so we can fix the API issue
                request.setAttribute("analysis", "API ERROR: " + body);
                request.getRequestDispatcher("result.jsp").forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("Error: " + e.getMessage());
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String content = (String) session.getAttribute("lastAnalysis");
        if (content == null) {
            response.sendRedirect("index.jsp");
        } else {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=Improved_Resume.pdf");
            try {
                Document doc = new Document();
                PdfWriter.getInstance(doc, response.getOutputStream());
                doc.open();
                doc.add(new Paragraph("ATS OPTIMIZATION REPORT"));
                doc.add(new Paragraph("--------------------------"));
                doc.add(new Paragraph(content));
                doc.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}