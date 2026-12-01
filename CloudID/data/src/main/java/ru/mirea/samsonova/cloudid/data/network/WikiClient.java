package ru.mirea.samsonova.cloudid.data.network;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.Dns;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class WikiClient {
    private static final String BASE_URL = "https://ru.wikipedia.org/api/rest_v1/";
    private static final String AGENT = "CloudID/1.0 (https://github.com/seaG7/rep123; MIREA coursework) okhttp";

    private WikiClient() {
    }

    public static WikiApi create() {
        Dns ipv4First = hostname -> {
            List<InetAddress> all = Dns.SYSTEM.lookup(hostname);
            List<InetAddress> ordered = new ArrayList<>(all.size());
            for (InetAddress address : all) {
                if (address instanceof Inet4Address) {
                    ordered.add(address);
                }
            }
            for (InetAddress address : all) {
                if (!(address instanceof Inet4Address)) {
                    ordered.add(address);
                }
            }
            return ordered;
        };

        OkHttpClient client = new OkHttpClient.Builder()
                .dns(ipv4First)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .callTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request request = chain.request().newBuilder()
                            .header("User-Agent", AGENT)
                            .header("Api-User-Agent", AGENT)
                            .header("Accept", "application/json")
                            .build();
                    return chain.proceed(request);
                })
                .build();
        return new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(WikiApi.class);
    }
}
