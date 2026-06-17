package com.example.a3090_project.models;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

public class VolleyMultipartRequest extends Request<NetworkResponse> {
    private final Response.Listener<NetworkResponse> listener;
    private final Map<String, String> params;
    private final Map<String, DataPart> byteParts;
    private final String boundary = "----WebKitFormBoundary" + System.currentTimeMillis();

    public static class DataPart {
        public final String fileName;
        public final byte[] content;
        public final String type;

        public DataPart(String name, byte[] data, String type) {
            this.fileName = name;
            this.content = data;
            this.type = type;
        }
    }

    public VolleyMultipartRequest(int method, String url,
                                  Map<String, String> params,
                                  Map<String, DataPart> byteParts,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        this.listener = listener;
        this.params = params;
        this.byteParts = byteParts;
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data;boundary=" + boundary;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    bos.write(("--" + boundary + "\r\n").getBytes());
                    bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"\r\n\r\n").getBytes());
                    bos.write((entry.getValue() + "\r\n").getBytes());
                }
            }

            if (byteParts != null) {
                for (Map.Entry<String, DataPart> entry : byteParts.entrySet()) {
                    DataPart part = entry.getValue();
                    bos.write(("--" + boundary + "\r\n").getBytes());
                    bos.write(("Content-Disposition: form-data; name=\"" + entry.getKey() + "\"; filename=\"" + part.fileName + "\"\r\n").getBytes());
                    bos.write(("Content-Type: " + part.type + "\r\n\r\n").getBytes());
                    bos.write(part.content);
                    bos.write("\r\n".getBytes());
                }
            }

            bos.write(("--" + boundary + "--\r\n").getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return bos.toByteArray();
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
    }


    public String getBoundary() {
        return boundary;
    }




    @Override
    protected void deliverResponse(NetworkResponse response) {
        listener.onResponse(response);
    }
}

