package MyPackage;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.*;

import com.google.gson.*;


import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/**
 * Servlet implementation class MyServlet
 */
@WebServlet("/MyServlet")
public class MyServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public MyServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		//String inputData = request.getParameter("userInput");
		
		
		//API SETUP
		String apikey = "3fe1ba954b0f3d9f9050138d77609451";
		String city = request.getParameter("city");

		System.out.println("City received: " + city);

		
		String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q=" 
                + URLEncoder.encode(city, "UTF-8") 
                + "&appid=" + apikey + "&units=metric";

		
		
		//API Integration
		try {
		URL url = new URL(apiUrl);
		HttpURLConnection connection = (HttpURLConnection) url.openConnection();
		connection.setRequestMethod("GET");
		
		//Reading the data from network.
		InputStream inputStream = connection.getInputStream();
		InputStreamReader reader = new InputStreamReader(inputStream);
		
		//Want to store in String.
		
		StringBuilder responseContent = new StringBuilder();
		
		//For input taking create a scanner object
		Scanner sc = new Scanner(reader);
		
		
		while(sc.hasNext()) {
			responseContent.append(sc.nextLine());
		}
		sc.close();
		
		//System.out.println(responseContent);
		
		//TypeCasting= Parsing the data into JSON.
		Gson gson = new Gson();
		JsonObject jsonObject = gson.fromJson(responseContent.toString(), JsonObject.class);

		//System.out.print(jsonObject);
		
		//Date & Time
		long dateTimestamp = jsonObject.get("dt").getAsLong() * 1000;
		String date = new Date(dateTimestamp).toString();
		
		//Temperature
		double temperatureCelsius = jsonObject.getAsJsonObject("main").get("temp").getAsDouble();

		
		//Humidity
		int humidity = jsonObject.getAsJsonObject("main").get("humidity").getAsInt();
		
		//Wind Speed
		double windSpeed = jsonObject.getAsJsonObject("wind").get("speed").getAsDouble();
		
		//Weather Condition
		String weatherCondition = jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
		
		//Set the data as request attributes
		request.setAttribute("date", date);
		request.setAttribute("city", city);
		request.setAttribute("temperature", temperatureCelsius);
		request.setAttribute("weatherCondition", weatherCondition);
		request.setAttribute("humidity", humidity);
		request.setAttribute("windSpeed", windSpeed);
		request.setAttribute("weatherData", responseContent.toString());
		
		connection.disconnect();
		
		//Forward the request to the weather.jsp page for rending
		request.getRequestDispatcher("index.jsp").forward(request, response);
		
		}
		catch(Exception e) {
			 response.getWriter().println("{\"error\":\"Failed to fetch weather data: " + e.getMessage() + "\"}");
		}
		
	}

}
