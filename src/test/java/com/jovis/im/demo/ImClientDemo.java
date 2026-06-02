package com.jovis.im.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketClientCompressionHandler;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * IM客户端测试Demo
 * <p>
 * 独立可运行的main程序，用于演示和测试IM服务端的单聊、群聊功能。
 * 使用前请确保服务端已启动：HTTP端口8081，WebSocket端口9090
 */
public class ImClientDemo {

    private static final String BASE_URL = "http://localhost:8081";
    private static final String WS_URL = "ws://localhost:9090/ws";
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 用于存储测试过程中的关键数据
    private static long privateMsgId = -1;
    private static String groupId = null;
    private static long groupMsgId = -1;

    // =====================================================================
    // main入口
    // =====================================================================

    public static void main(String[] args) throws Exception {
        printBanner();

        // 步骤1：账号准备
        step1_prepareAccounts();

        // 步骤2：好友关系
        step2_friendRelation();

        // 步骤3：建立WebSocket连接
        WebSocketClient wsA = new WebSocketClient("user_A");
        WebSocketClient wsB = new WebSocketClient("user_B");
        WebSocketClient wsC = new WebSocketClient("user_C");

        step3_connectWebSocket(wsA, wsB, wsC);

        // 步骤4：单聊测试
        step4_privateChat(wsA, wsB);

        // 步骤5：群聊测试
        step5_groupChat(wsB, wsC);

        // 步骤6：清理
        step6_cleanup(wsA, wsB, wsC);
    }

    // =====================================================================
    // 步骤1：账号准备
    // =====================================================================

    private static void step1_prepareAccounts() throws Exception {
        printStepHeader("步骤1 - 账号准备");

        // 导入账号
        String[] userIds = {"user_A", "user_B", "user_C"};
        String[] nicknames = {"用户A", "用户B", "用户C"};

        for (int i = 0; i < userIds.length; i++) {
            Map<String, String> importDto = Map.of(
                    "userId", userIds[i],
                    "nickname", nicknames[i]
            );
            String resp = post("/api/account/import", importDto);
            System.out.println("  [导入账号] " + userIds[i] + " -> " + parseCode(resp));
        }

        // 设置用户资料
        for (int i = 0; i < userIds.length; i++) {
            Map<String, Object> profileDto = Map.of(
                    "userId", userIds[i],
                    "nickname", nicknames[i],
                    "gender", i % 2 == 0 ? 1 : 2,
                    "signature", "我是" + nicknames[i]
            );
            String resp = post("/api/profile/set", profileDto);
            System.out.println("  [设置资料] " + userIds[i] + " -> " + parseCode(resp));
        }

        System.out.println("  账号准备完成！\n");
    }

    // =====================================================================
    // 步骤2：好友关系
    // =====================================================================

    private static void step2_friendRelation() throws Exception {
        printStepHeader("步骤2 - 好友关系");

        // A 添加 B 为好友
        Map<String, String> addAB = Map.of(
                "userId", "user_A",
                "friendId", "user_B",
                "remark", "好朋友B"
        );
        String r1 = post("/api/relation/friend/add", addAB);
        System.out.println("  [A添加B为好友] -> " + parseCode(r1));

        // A 添加 C 为好友
        Map<String, String> addAC = Map.of(
                "userId", "user_A",
                "friendId", "user_C",
                "remark", "好朋友C"
        );
        String r2 = post("/api/relation/friend/add", addAC);
        System.out.println("  [A添加C为好友] -> " + parseCode(r2));

        // 查询A的好友列表
        String friendList = get("/api/relation/friend/list/user_A");
        JsonNode friends = parseData(friendList);
        System.out.println("  [A的好友列表]");
        if (friends != null && friends.isArray()) {
            friends.forEach(f -> System.out.println("    - " + f.path("friendId").asText()
                    + " (备注: " + f.path("remark").asText() + ")"));
        }

        System.out.println("  好友关系设置完成！\n");
    }

    // =====================================================================
    // 步骤3：WebSocket连接
    // =====================================================================

    private static void step3_connectWebSocket(WebSocketClient wsA,
                                                WebSocketClient wsB,
                                                WebSocketClient wsC) throws Exception {
        printStepHeader("步骤3 - WebSocket连接");

        wsA.connect();
        wsB.connect();
        wsC.connect();

        // 等待连接建立
        Thread.sleep(500);

        // 发送认证消息
        wsA.auth();
        wsB.auth();
        wsC.auth();

        // 等待认证响应
        Thread.sleep(500);

        System.out.println("  WebSocket连接建立完成！\n");
    }

    // =====================================================================
    // 步骤4：单聊测试
    // =====================================================================

    private static void step4_privateChat(WebSocketClient wsA, WebSocketClient wsB) throws Exception {
        printStepHeader("步骤4 - 单聊测试");

        // A发消息给B
        Map<String, Object> msgAtoB = Map.of(
                "fromId", "user_A",
                "toId", "user_B",
                "content", "你好，我是A",
                "msgType", 1
        );
        String sendResp1 = post("/api/private-chat/send", msgAtoB);
        System.out.println("  [A->B发消息] 内容: 你好，我是A -> " + parseCode(sendResp1));
        JsonNode msgData1 = parseData(sendResp1);
        if (msgData1 != null && msgData1.has("msgId")) {
            privateMsgId = msgData1.get("msgId").asLong();
            System.out.println("  消息ID: " + privateMsgId);
        }

        // 等待WebSocket推送
        Thread.sleep(800);
        System.out.println();

        // B回复A
        Map<String, Object> msgBtoA = Map.of(
                "fromId", "user_B",
                "toId", "user_A",
                "content", "你好A，我是B",
                "msgType", 1
        );
        String sendResp2 = post("/api/private-chat/send", msgBtoA);
        System.out.println("  [B->A回复] 内容: 你好A，我是B -> " + parseCode(sendResp2));

        // 等待WebSocket推送
        Thread.sleep(800);
        System.out.println();

        // 查询A和B的聊天记录
        String messages = get("/api/private-chat/messages?userId=user_A&oppositeId=user_B&limit=20");
        JsonNode msgList = parseData(messages);
        System.out.println("  [A-B聊天记录]");
        if (msgList != null && msgList.isArray()) {
            msgList.forEach(m -> System.out.println("    [" + m.path("fromId").asText()
                    + " -> " + m.path("toId").asText() + "] "
                    + m.path("content").asText()
                    + "  (msgId=" + m.path("msgId").asLong() + ")"));
        }

        // 撤回A->B的消息
        if (privateMsgId > 0) {
            String revokeResp = post("/api/private-chat/revoke?operatorId=user_A&msgId=" + privateMsgId, null);
            System.out.println("\n  [撤回消息] msgId=" + privateMsgId + " -> " + parseCode(revokeResp));
            Thread.sleep(500);
        }

        System.out.println("\n  单聊测试完成！\n");
    }

    // =====================================================================
    // 步骤5：群聊测试
    // =====================================================================

    private static void step5_groupChat(WebSocketClient wsB, WebSocketClient wsC) throws Exception {
        printStepHeader("步骤5 - 群聊测试");

        // 创建群组（群主A，成员B、C）
        Map<String, Object> createDto = Map.of(
                "name", "测试群组",
                "ownerId", "user_A",
                "memberList", List.of("user_B", "user_C"),
                "announcement", "这是测试群公告",
                "maxMember", 200
        );
        String createResp = post("/api/group/create", createDto);
        System.out.println("  [创建群组] -> " + parseCode(createResp));
        JsonNode groupData = parseData(createResp);
        if (groupData != null && groupData.has("groupId")) {
            groupId = groupData.get("groupId").asText();
            System.out.println("  群组ID: " + groupId);
        }

        if (groupId == null) {
            System.out.println("  [错误] 群组创建失败，跳过群聊测试");
            return;
        }

        // 获取群详情
        String groupDetail = get("/api/group/" + groupId);
        JsonNode gd = parseData(groupDetail);
        System.out.println("  [群详情] 名称=" + (gd != null ? gd.path("name").asText() : "N/A")
                + " 群主=" + (gd != null ? gd.path("ownerId").asText() : "N/A"));

        // 获取群成员
        String groupMembers = get("/api/group/" + groupId + "/members");
        JsonNode members = parseData(groupMembers);
        System.out.println("  [群成员列表]");
        if (members != null && members.isArray()) {
            members.forEach(m -> System.out.println("    - " + m.path("userId").asText()
                    + " 角色=" + m.path("role").asInt()));
        }

        System.out.println();

        // A在群里发消息
        Map<String, Object> groupMsg1 = Map.of(
                "groupId", groupId,
                "fromId", "user_A",
                "content", "大家好，群聊测试",
                "msgType", 1
        );
        String gSendResp1 = post("/api/group/message/send", groupMsg1);
        System.out.println("  [A->群] 内容: 大家好，群聊测试 -> " + parseCode(gSendResp1));
        JsonNode gMsgData1 = parseData(gSendResp1);
        if (gMsgData1 != null && gMsgData1.has("msgId")) {
            groupMsgId = gMsgData1.get("msgId").asLong();
            System.out.println("  群消息ID: " + groupMsgId);
        }

        // 等待WebSocket推送
        Thread.sleep(800);
        System.out.println();

        // B在群里回复
        Map<String, Object> groupMsg2 = Map.of(
                "groupId", groupId,
                "fromId", "user_B",
                "content", "收到！",
                "msgType", 1
        );
        String gSendResp2 = post("/api/group/message/send", groupMsg2);
        System.out.println("  [B->群] 内容: 收到！ -> " + parseCode(gSendResp2));

        // 等待WebSocket推送
        Thread.sleep(800);
        System.out.println();

        // 拉取群历史消息
        String groupHistory = get("/api/group/" + groupId + "/messages?limit=20");
        JsonNode historyList = parseData(groupHistory);
        System.out.println("  [群历史消息]");
        if (historyList != null && historyList.isArray()) {
            historyList.forEach(m -> System.out.println("    [" + m.path("fromId").asText()
                    + " -> 群" + groupId + "] "
                    + m.path("content").asText()
                    + "  (msgId=" + m.path("msgId").asLong() + ")"));
        }

        // 撤回群消息
        if (groupMsgId > 0) {
            String gRevokeResp = post("/api/group/message/revoke?operatorId=user_A&msgId=" + groupMsgId, null);
            System.out.println("\n  [撤回群消息] msgId=" + groupMsgId + " -> " + parseCode(gRevokeResp));
            Thread.sleep(500);
        }

        System.out.println("\n  群聊测试完成！\n");
    }

    // =====================================================================
    // 步骤6：清理
    // =====================================================================

    private static void step6_cleanup(WebSocketClient wsA,
                                       WebSocketClient wsB,
                                       WebSocketClient wsC) throws Exception {
        printStepHeader("步骤6 - 清理");

        wsA.close();
        wsB.close();
        wsC.close();

        System.out.println("  所有WebSocket连接已关闭");
        System.out.println();
        printSummary();
    }

    // =====================================================================
    // HTTP工具方法
    // =====================================================================

    /**
     * POST请求，body为null时走表单参数（含?号的路径）
     */
    private static String post(String path, Object body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path));

        if (body != null) {
            String json = objectMapper.writeValueAsString(body);
            builder.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        } else {
            // 无body（用于带query param的POST，如撤回消息）
            builder.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.noBody());
        }

        HttpResponse<String> response = httpClient.send(builder.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return response.body();
    }

    /**
     * GET请求
     */
    private static String get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return response.body();
    }

    /**
     * 解析响应code字段
     */
    private static String parseCode(String json) {
        try {
            if (json == null || json.isBlank()) return "[空响应]";
            JsonNode root = objectMapper.readTree(json);
            int code = root.path("code").asInt(-1);
            String msg = root.path("msg").asText("");
            return code == 0 ? "成功(code=0)" : "code=" + code + (msg.isBlank() ? "" : ", msg=" + msg);
        } catch (Exception e) {
            return "[解析失败] " + json;
        }
    }

    /**
     * 解析响应data字段
     */
    private static JsonNode parseData(String json) {
        try {
            if (json == null || json.isBlank()) return null;
            JsonNode root = objectMapper.readTree(json);
            return root.path("data");
        } catch (Exception e) {
            return null;
        }
    }

    // =====================================================================
    // 打印工具
    // =====================================================================

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       === IM客户端测试Demo ===               ║");
        System.out.println("║  HTTP: http://localhost:8081                      ║");
        System.out.println("║  WS  : ws://localhost:9090/ws                   ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println();
    }

    private static void printStepHeader(String title) {
        System.out.println("┌─────────────────────────────────────────");
        System.out.println("│ " + title);
        System.out.println("└─────────────────────────────────────────");
    }

    private static void printSummary() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║           测试结果汇总                                      ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  账号准备       : 完成                ║");
        System.out.println("║  好友关系       : 完成                ║");
        System.out.println("║  WebSocket连接  : 完成                ║");
        System.out.println("║  单聊测试       : 完成                ║");
        System.out.println("║  群聊测试       : " + (groupId != null ? "完成" : "失败") + "                ║");
        System.out.println("║  连接清理       : 完成                ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // =====================================================================
    // WebSocket客户端（Netty实现）
    // =====================================================================

    static class WebSocketClient {

        private final String userId;
        private Channel channel;
        private NioEventLoopGroup group;

        WebSocketClient(String userId) {
            this.userId = userId;
        }

        /**
         * 建立WebSocket连接
         */
        void connect() throws Exception {
            URI uri = URI.create(WS_URL);
            String host = uri.getHost();
            int port = uri.getPort();

            group = new NioEventLoopGroup(1);

            WebSocketClientHandshaker handshaker = WebSocketClientHandshakerFactory.newHandshaker(
                    uri,
                    WebSocketVersion.V13,
                    null,
                    true,
                    new DefaultHttpHeaders()
            );

            CountDownLatch handshakeLatch = new CountDownLatch(1);
            AtomicReference<Throwable> handshakeError = new AtomicReference<>();

            ClientHandler handler = new ClientHandler(userId, handshaker, handshakeLatch, handshakeError);

            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new HttpClientCodec());
                            pipeline.addLast(new HttpObjectAggregator(65536));
                            pipeline.addLast(WebSocketClientCompressionHandler.INSTANCE);
                            pipeline.addLast(handler);
                        }
                    });

            ChannelFuture future = bootstrap.connect(host, port).sync();
            channel = future.channel();

            // 等待握手完成（最多5秒）
            boolean ok = handshakeLatch.await(5, TimeUnit.SECONDS);
            if (!ok || handshakeError.get() != null) {
                Throwable err = handshakeError.get();
                System.err.println("  [" + userId + "] WebSocket握手失败: "
                        + (err != null ? err.getMessage() : "超时"));
            } else {
                System.out.println("  [" + userId + "] WebSocket连接成功");
            }
        }

        /**
         * 发送认证消息
         */
        void auth() {
            if (channel == null || !channel.isActive()) return;
            ObjectNode authMsg = objectMapper.createObjectNode();
            authMsg.put("type", "auth");
            authMsg.put("userId", userId);
            send(authMsg.toString());
        }

        /**
         * 发送文本消息帧
         */
        void send(String text) {
            if (channel != null && channel.isActive()) {
                channel.writeAndFlush(new TextWebSocketFrame(text));
            }
        }

        /**
         * 关闭连接
         */
        void close() {
            if (channel != null) {
                channel.close();
            }
            if (group != null) {
                group.shutdownGracefully(0, 200, TimeUnit.MILLISECONDS);
            }
            System.out.println("  [" + userId + "] WebSocket连接已关闭");
        }
    }

    // =====================================================================
    // Netty ChannelHandler
    // =====================================================================

    @ChannelHandler.Sharable
    static class ClientHandler extends SimpleChannelInboundHandler<Object> {

        private final String userId;
        private final WebSocketClientHandshaker handshaker;
        private final CountDownLatch handshakeLatch;
        private final AtomicReference<Throwable> handshakeError;

        ClientHandler(String userId,
                      WebSocketClientHandshaker handshaker,
                      CountDownLatch handshakeLatch,
                      AtomicReference<Throwable> handshakeError) {
            this.userId = userId;
            this.handshaker = handshaker;
            this.handshakeLatch = handshakeLatch;
            this.handshakeError = handshakeError;
        }

        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            handshaker.handshake(ctx.channel());
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
            Channel ch = ctx.channel();

            // 握手完成处理
            if (!handshaker.isHandshakeComplete()) {
                try {
                    handshaker.finishHandshake(ch, (io.netty.handler.codec.http.FullHttpResponse) msg);
                    handshakeLatch.countDown();
                } catch (WebSocketHandshakeException e) {
                    handshakeError.set(e);
                    handshakeLatch.countDown();
                }
                return;
            }

            // 接收WebSocket文本帧
            if (msg instanceof TextWebSocketFrame frame) {
                String text = frame.text();
                System.out.println("  [" + userId + " 收到消息] " + prettyPrint(text));
            } else if (msg instanceof CloseWebSocketFrame) {
                ch.close();
            } else if (msg instanceof PongWebSocketFrame) {
                // 忽略pong
            }
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            System.err.println("  [" + userId + "] WebSocket异常: " + cause.getMessage());
            if (!handshaker.isHandshakeComplete()) {
                handshakeError.set(cause);
                handshakeLatch.countDown();
            }
            ctx.close();
        }

        /**
         * 尝试美化JSON输出，失败则原样输出
         */
        private String prettyPrint(String json) {
            try {
                JsonNode node = objectMapper.readTree(json);
                // 简洁输出关键字段
                String type = node.path("type").asText();
                return switch (type) {
                    case "auth_resp" -> "{type=auth_resp, status=" + node.path("status").asText() + "}";
                    case "chat" -> "{type=chat, from=" + node.path("fromId").asText()
                            + ", to=" + node.path("toId").asText()
                            + ", content=" + node.path("content").asText() + "}";
                    case "group_chat" -> "{type=group_chat, groupId=" + node.path("groupId").asText()
                            + ", from=" + node.path("fromId").asText()
                            + ", content=" + node.path("content").asText() + "}";
                    case "heartbeat_resp" -> "{type=heartbeat_resp}";
                    default -> json;
                };
            } catch (Exception e) {
                return json;
            }
        }
    }
}
