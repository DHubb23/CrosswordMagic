package edu.jsu.mcis.cs408.crosswordmagic.model.dao;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class WebServiceDAO {

    private final String TAG = "WebServiceDAO";
    private final DAOFactory daoFactory;
    private final String HTTP_METHOD = "GET";
    private final String ROOT_URL = "http://ec2-3-137-195-31.us-east-2.compute.amazonaws.com:8080/CrosswordMagicServer/puzzle";
    private String requestUrl;
    private ExecutorService pool;

    WebServiceDAO(DAOFactory daoFactory) { this.daoFactory = daoFactory; }

    public JSONArray list() {
        requestUrl = ROOT_URL;
        JSONArray result = null;
        try {
            pool = Executors.newSingleThreadExecutor();
            Future<String> pending = pool.submit(new CallableHTTPRequest());
            String response = pending.get();
            pool.shutdown();
            result = new JSONArray(response);
        }
        catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    public JSONObject getPuzzleData(int webId) {
        requestUrl = ROOT_URL + "?id=" + webId;

        JSONObject json = null;
        try {
            pool = Executors.newSingleThreadExecutor();
            Future<String> pending = pool.submit(new CallableHTTPRequest());
            String response = pending.get();
            pool.shutdown();

            if (response != null && !response.isEmpty()) {
                json = new JSONObject(response);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return json;
    }

    public class CallableHTTPRequest implements Callable<String> {
        @Override
        public String call() {
            StringBuilder r = new StringBuilder();
            try {
                URL url = new URL(requestUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod(HTTP_METHOD);
                conn.setDoInput(true);
                conn.connect();

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        r.append(line);
                    }
                    reader.close();
                }
                conn.disconnect();
            } catch (Exception e) {
                android.util.Log.e("WEB_DAO_DEBUG", "CONNECTION ERROR: " + e.getMessage());
                e.printStackTrace();
            }
            return r.toString().trim();
        }
    }
}


