# Jovis IM 服务端接口文档

## 统一响应格式

所有接口均返回以下 JSON 结构：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

| 字段      | 类型      | 说明             |
| ------- | ------- | -------------- |
| code    | Integer | 错误码，0 表示成功     |
| message | String  | 错误描述信息         |
| data    | Object  | 返回数据，失败时为 null |

## 错误码列表

### 通用错误码

| 错误码 | 说明      |
| --- | ------- |
| 0   | 成功      |
| 400 | 参数错误    |
| 404 | 资源不存在   |
| 500 | 服务器内部错误 |

### 账号相关（1xxx）

| 错误码  | 说明    |
| ---- | ----- |
| 1001 | 账号不存在 |
| 1002 | 账号已存在 |

### 关系链相关（2xxx）

| 错误码  | 说明     |
| ---- | ------ |
| 2001 | 好友已存在  |
| 2002 | 好友不存在  |
| 2003 | 黑名单已存在 |

### 群组相关（3xxx）

| 错误码  | 说明      |
| ---- | ------- |
| 3001 | 群组不存在   |
| 3002 | 不是群成员   |
| 3003 | 群成员已被禁言 |

### 消息相关（4xxx）

| 错误码  | 说明    |
| ---- | ----- |
| 4001 | 消息不存在 |
| 4002 | 消息已撤回 |

## 枚举值说明

### 账号状态（AccountStatus）

| 值   | 说明  |
| --- | --- |
| 0   | 正常  |
| 1   | 禁用  |

### 联系人类型（ContactType）

| 值   | 说明  |
| --- | --- |
| 1   | 私聊  |
| 2   | 群聊  |

### 群成员角色（GroupMemberRole）

| 值   | 说明   |
| --- | ---- |
| 1   | 群主   |
| 2   | 管理员  |
| 3   | 普通成员 |

### 消息类型（MessageType）

| 值   | 说明   |
| --- | ---- |
| 1   | 文本   |
| 2   | 图片   |
| 3   | 文件   |
| 4   | 语音   |
| 5   | 视频   |
| 6   | 定位消息 |
| 7   | 分享消息 |

### 消息状态（MessageStatus）

| 值   | 说明  |
| --- | --- |
| 0   | 正常  |
| 1   | 已撤回 |
| 2   | 已删除 |

### 回调类型（CallbackType）

| 值                    | 说明      |
| -------------------- | ------- |
| USER_ONLINE          | 用户上线    |
| USER_OFFLINE         | 用户下线    |
| HEARTBEAT_TIMEOUT    | 心跳超时    |
| FRIEND_ADDED         | 添加好友之后  |
| BLACKLIST_ADDED      | 添加黑名单之后 |
| PRIVATE_MESSAGE_SENT | 发单聊消息之后 |
| GROUP_CREATED        | 创建群组之后  |
| GROUP_MEMBER_JOINED  | 新成员入群之后 |
| GROUP_MEMBER_LEFT    | 群成员离开之后 |
| GROUP_MESSAGE_SENT   | 群内发言之后  |
| GROUP_DISMISSED      | 群组解散之后  |

---

## 扩展功能、文件上传

基础路径：`/api/file`

### 0.1 上传图片

- **接口名称**：上传图片
- **请求方式**：POST
- **请求URL**：`/api/file/upload/image`
- **Content-Type**：`multipart/form-data`

#### 请求参数（Form-Data）

| 字段   | 类型   | 必填  | 说明   |
| ---- | ---- | --- | ---- |
| file | File | 是   | 图片文件 |

**限制说明：**

- 支持格式：`jpg`、`jpeg`、`png`、`gif`、`webp`
- 文件大小：不超过 **50MB**

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "url": "https://cos.example.com/image/20260522/abc123.jpg",
    "fileName": "photo.jpg",
    "fileSize": "204800"
  }
}
```

#### 响应字段说明

| 字段       | 类型     | 说明                                  |
| -------- | ------ | ----------------------------------- |
| url      | String | 图片访问URL，可直接用于 MessageExtra.imageUrl |
| fileName | String | 原始文件名                               |
| fileSize | String | 文件大小（字节）                            |

---

### 0.2 上传音频

- **接口名称**：上传音频
- **请求方式**：POST
- **请求URL**：`/api/file/upload/audio`
- **Content-Type**：`multipart/form-data`

#### 请求参数（Form-Data）

| 字段   | 类型   | 必填  | 说明   |
| ---- | ---- | --- | ---- |
| file | File | 是   | 音频文件 |

**限制说明：**

- 支持格式：`mp3`、`wav`、`aac`、`m4a`、`amr`
- 文件大小：不超过 **20MB**

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "url": "https://cos.example.com/audio/20260522/def456.mp3",
    "fileName": "voice.mp3",
    "fileSize": "512000"
  }
}
```

#### 响应字段说明

| 字段       | 类型     | 说明                                  |
| -------- | ------ | ----------------------------------- |
| url      | String | 音频访问URL，可直接用于 MessageExtra.audioUrl |
| fileName | String | 原始文件名                               |
| fileSize | String | 文件大小（字节）                            |

---

## 一、账号管理

基础路径：`/api/account`

### 1.1 导入单个账号

- **接口名称**：导入账号
- **请求方式**：POST
- **请求URL**：`/api/account/import`

#### 请求参数（Body - JSON）

| 字段       | 类型     | 必填  | 说明   |
| -------- | ------ | --- | ---- |
| userId   | String | 是   | 用户ID |
| nickname | String | 否   | 昵称   |

#### 请求示例

```json
{
  "userId": "user001",
  "nickname": "张三"
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 1.2 批量导入账号

- **接口名称**：批量导入账号
- **请求方式**：POST
- **请求URL**：`/api/account/batch-import`

#### 请求参数（Body - JSON）

| 字段       | 类型                       | 必填  | 说明   |
| -------- | ------------------------ | --- | ---- |
| accounts | List\<AccountImportDto\> | 是   | 账号列表 |

**AccountImportDto 结构：**

| 字段       | 类型     | 必填  | 说明   |
| -------- | ------ | --- | ---- |
| userId   | String | 是   | 用户ID |
| nickname | String | 否   | 昵称   |

#### 请求示例

```json
{
  "accounts": [
    { "userId": "user001", "nickname": "张三" },
    { "userId": "user002", "nickname": "李四" }
  ]
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 1.3 查询账号

- **接口名称**：查询账号
- **请求方式**：GET
- **请求URL**：`/api/account/{userId}`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": "user001",
    "nickname": "张三",
    "status": 0,
    "createTime": "2026-05-22T10:30:00"
  }
}
```

#### 响应字段说明

| 字段         | 类型      | 说明                       |
| ---------- | ------- | ------------------------ |
| userId     | String  | 用户ID                     |
| nickname   | String  | 昵称                       |
| status     | Integer | 账号状态，参考 AccountStatus 枚举 |
| createTime | String  | 创建时间                     |

---

### 1.4 删除账号

- **接口名称**：删除账号
- **请求方式**：DELETE
- **请求URL**：`/api/account/{userId}`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 1.5 查询在线状态

- **接口名称**：查询在线状态
- **请求方式**：GET
- **请求URL**：`/api/account/{userId}/online-status`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": "user001",
    "online": true
  }
}
```

#### 响应字段说明

| 字段     | 类型      | 说明   |
| ------ | ------- | ---- |
| userId | String  | 用户ID |
| online | Boolean | 是否在线 |

---

### 1.6 搜索用户（按昵称）

- **接口名称**：搜索用户
- **请求方式**：GET
- **请求URL**：`/api/account/search`
- **说明**：根据昵称模糊搜索用户，最多返回 20 条结果

#### 请求参数（Query）

| 字段       | 类型     | 必填  | 说明       |
| -------- | ------ | --- | -------- |
| nickname | String | 是   | 搜索昵称关键字 |

#### 请求示例

```
GET /api/account/search?nickname=小明
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "userId": "user001",
      "nickname": "小明",
      "status": 1,
      "createTime": "2026-05-20 10:00:00"
    },
    {
      "userId": "user008",
      "nickname": "小明同学",
      "status": 1,
      "createTime": "2026-05-21 14:30:00"
    }
  ]
}
```

#### 响应字段说明

| 字段       | 类型      | 说明              |
| ---------- | --------- | --------------- |
| userId     | String    | 用户ID            |
| nickname   | String    | 用户昵称            |
| status     | Integer   | 账号状态（1=正常）    |
| createTime | String    | 创建时间            |

---

## 二、资料管理

基础路径：`/api/profile`

### 2.1 设置资料

- **接口名称**：设置用户资料
- **请求方式**：POST
- **请求URL**：`/api/profile/set`

#### 请求参数（Body - JSON）

| 字段        | 类型      | 必填  | 说明               |
| --------- | ------- | --- | ---------------- |
| userId    | String  | 是   | 用户ID             |
| nickname  | String  | 否   | 昵称               |
| avatar    | String  | 否   | 头像URL            |
| gender    | Integer | 否   | 性别               |
| signature | String  | 否   | 个性签名             |
| email     | String  | 否   | 邮箱               |
| phone     | String  | 否   | 手机号              |
| birthday  | String  | 否   | 生日，格式：yyyy-MM-dd |

#### 请求示例

```json
{
  "userId": "user001",
  "nickname": "张三",
  "avatar": "https://example.com/avatar/001.png",
  "gender": 1,
  "signature": "Hello World",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "birthday": "1995-06-15"
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 2.2 查询资料

- **接口名称**：查询用户资料
- **请求方式**：GET
- **请求URL**：`/api/profile/{userId}`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": "user001",
    "nickname": "张三",
    "avatar": "https://example.com/avatar/001.png",
    "gender": 1,
    "signature": "Hello World",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "birthday": "1995-06-15",
    "updateTime": "2026-05-22T10:30:00"
  }
}
```

#### 响应字段说明

| 字段         | 类型      | 说明     |
| ---------- | ------- | ------ |
| userId     | String  | 用户ID   |
| nickname   | String  | 昵称     |
| avatar     | String  | 头像URL  |
| gender     | Integer | 性别     |
| signature  | String  | 个性签名   |
| email      | String  | 邮箱     |
| phone      | String  | 手机号    |
| birthday   | String  | 生日     |
| updateTime | String  | 最后更新时间 |

---

## 三、关系链管理

基础路径：`/api/relation`

### 3.1 添加好友

- **接口名称**：添加好友
- **请求方式**：POST
- **请求URL**：`/api/relation/friend/add`

#### 请求参数（Body - JSON）

| 字段       | 类型     | 必填  | 说明   |
| -------- | ------ | --- | ---- |
| userId   | String | 是   | 用户ID |
| friendId | String | 是   | 好友ID |
| remark   | String | 否   | 好友备注 |

#### 请求示例

```json
{
  "userId": "user001",
  "friendId": "user002",
  "remark": "老同学"
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 3.2 删除好友

- **接口名称**：删除好友
- **请求方式**：DELETE
- **请求URL**：`/api/relation/friend/delete`

#### 请求参数（Query）

| 字段       | 类型     | 必填  | 说明   |
| -------- | ------ | --- | ---- |
| userId   | String | 是   | 用户ID |
| friendId | String | 是   | 好友ID |

#### 请求示例

```
DELETE /api/relation/friend/delete?userId=user001&friendId=user002
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 3.3 获取好友列表

- **接口名称**：获取好友列表
- **请求方式**：GET
- **请求URL**：`/api/relation/friend/list/{userId}`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "userId": "user001",
      "friendId": "user002",
      "remark": "老同学",
      "nickname": "李四",
      "addTime": "2026-05-20T14:00:00"
    },
    {
      "userId": "user001",
      "friendId": "user003",
      "remark": "",
      "nickname": "王五",
      "addTime": "2026-05-21T09:30:00"
    }
  ]
}
```

#### 响应字段说明

| 字段       | 类型     | 说明   |
| -------- | ------ | ---- |
| userId   | String | 用户ID |
| friendId | String | 好友ID |
| remark   | String | 好友备注 |
| nickname | String | 好友昵称 |
| addTime  | String | 添加时间 |

---

### 3.4 添加黑名单

- **接口名称**：添加黑名单
- **请求方式**：POST
- **请求URL**：`/api/relation/blacklist/add`

#### 请求参数（Query）

| 字段      | 类型     | 必填  | 说明       |
| ------- | ------ | --- | -------- |
| userId  | String | 是   | 用户ID     |
| blockId | String | 是   | 被拉黑的用户ID |

#### 请求示例

```
POST /api/relation/blacklist/add?userId=user001&blockId=user004
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 3.5 删除黑名单

- **接口名称**：删除黑名单
- **请求方式**：DELETE
- **请求URL**：`/api/relation/blacklist/delete`

#### 请求参数（Query）

| 字段      | 类型     | 必填  | 说明          |
| ------- | ------ | --- | ----------- |
| userId  | String | 是   | 用户ID        |
| blockId | String | 是   | 被移出黑名单的用户ID |

#### 请求示例

```
DELETE /api/relation/blacklist/delete?userId=user001&blockId=user004
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 3.6 获取黑名单列表

- **接口名称**：获取黑名单列表
- **请求方式**：GET
- **请求URL**：`/api/relation/blacklist/list/{userId}`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    "user004",
    "user005"
  ]
}
```

---

## 四、最近联系人

基础路径：`/api/recent-contact`

### 4.1 获取最近联系人列表

- **接口名称**：获取最近联系人列表
- **请求方式**：GET
- **请求URL**：`/api/recent-contact/list/{userId}`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "contactId": "user002",
      "contactType": 1,
      "lastMsgTime": "2026-05-22T10:30:00",
      "lastMsgContent": "你好！",
      "nickname": "李四"
    },
    {
      "contactId": "group001",
      "contactType": 2,
      "lastMsgTime": "2026-05-22T09:15:00",
      "lastMsgContent": "大家早上好",
      "nickname": "项目交流群"
    }
  ]
}
```

#### 响应字段说明

| 字段             | 类型      | 说明                                 |
| -------------- | ------- | ---------------------------------- |
| contactId      | String  | 联系人ID（用户ID或群组ID）                   |
| contactType    | Integer | 联系人类型，参考 ContactType 枚举（1-私聊，2-群聊） |
| lastMsgTime    | String  | 最后一条消息时间                           |
| lastMsgContent | String  | 最后一条消息内容                           |
| nickname       | String  | 联系人昵称                              |

---

### 4.2 删除最近联系人

- **接口名称**：删除最近联系人
- **请求方式**：DELETE
- **请求URL**：`/api/recent-contact/delete`

#### 请求参数（Query）

| 字段          | 类型      | 必填  | 说明               |
| ----------- | ------- | --- | ---------------- |
| userId      | String  | 是   | 用户ID             |
| contactId   | String  | 是   | 联系人ID            |
| contactType | Integer | 是   | 联系人类型（1-私聊，2-群聊） |

#### 请求示例

```
DELETE /api/recent-contact/delete?userId=user001&contactId=user002&contactType=1
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

## 五、单聊消息

基础路径：`/api/private-chat`

### 5.1 发送单聊消息

- **接口名称**：发送单聊消息
- **请求方式**：POST
- **请求URL**：`/api/private-chat/send`

#### 请求参数（Body - JSON）

| 字段      | 类型      | 必填  | 说明                                 |
| ------- | ------- | --- | ---------------------------------- |
| fromId  | String  | 是   | 发送者ID                              |
| toId    | String  | 是   | 接收者ID                              |
| content | String  | 是   | 消息内容（图片/音频/定位/分享类型可填描述或留空）         |
| msgType | Integer | 是   | 消息类型，参考 MessageType 枚举             |
| extra   | Object  | 否   | 消息附加信息，参考 MessageExtra 说明，非文本消息时携带 |

#### 请求示例

**文本消息：**

```json
{
  "fromId": "user001",
  "toId": "user002",
  "content": "你好！",
  "msgType": 1
}
```

**图片消息：**

```json
{
  "fromId": "user001",
  "toId": "user002",
  "content": "[图片]",
  "msgType": 2,
  "extra": {
    "imageUrl": "https://cos.example.com/image/20260522/abc123.jpg",
    "thumbnailUrl": "https://cos.example.com/image/20260522/abc123_thumb.jpg",
    "imageWidth": 1080,
    "imageHeight": 720,
    "fileSize": 204800
  }
}
```

**音频消息：**

```json
{
  "fromId": "user001",
  "toId": "user002",
  "content": "[语音]",
  "msgType": 4,
  "extra": {
    "audioUrl": "https://cos.example.com/audio/20260522/def456.mp3",
    "duration": 15
  }
}
```

**定位消息：**

```json
{
  "fromId": "user001",
  "toId": "user002",
  "content": "[位置]",
  "msgType": 6,
  "extra": {
    "latitude": 39.9042,
    "longitude": 116.4074,
    "address": "北京市东城区天安门广场",
    "poiName": "天安门广场"
  }
}
```

**分享消息：**

```json
{
  "fromId": "user001",
  "toId": "user002",
  "content": "[分享]",
  "msgType": 7,
  "extra": {
    "shareTitle": "Jovis IM - 高性能即时通讯框架",
    "shareDesc": "基于 Netty + Spring Boot 构建的 IM 服务端",
    "shareUrl": "https://example.com/jovis",
    "shareThumbUrl": "https://example.com/jovis/logo.png"
  }
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "msgId": 100001,
    "fromId": "user001",
    "toId": "user002",
    "content": "你好！",
    "msgType": 1,
    "extra": null,
    "status": 0,
    "sendTime": "2026-05-22T10:30:00"
  }
}
```

#### 响应字段说明

| 字段       | 类型      | 说明                        |
| -------- | ------- | ------------------------- |
| msgId    | Long    | 消息ID                      |
| fromId   | String  | 发送者ID                     |
| toId     | String  | 接收者ID                     |
| content  | String  | 消息内容                      |
| msgType  | Integer | 消息类型，参考 MessageType 枚举    |
| extra    | Object  | 消息附加信息，参考 MessageExtra 说明 |
| status   | Integer | 消息状态，参考 MessageStatus 枚举  |
| sendTime | String  | 发送时间                      |

---

### 5.2 拉取单聊历史消息

- **接口名称**：拉取单聊历史消息
- **请求方式**：GET
- **请求URL**：`/api/private-chat/messages`

#### 请求参数（Query）

| 字段         | 类型      | 必填  | 说明                              |
| ---------- | ------- | --- | ------------------------------- |
| userId     | String  | 是   | 当前用户ID                          |
| oppositeId | String  | 是   | 对方用户ID                          |
| lastMsgId  | Long    | 否   | 上次拉取的最后一条消息ID，用于分页，不传则从最新消息开始拉取 |
| limit      | Integer | 否   | 拉取条数，默认20                       |

#### 请求示例

```
GET /api/private-chat/messages?userId=user001&oppositeId=user002&lastMsgId=100050&limit=20
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "msgId": 100049,
      "fromId": "user002",
      "toId": "user001",
      "content": "好的，收到",
      "msgType": 1,
      "status": 0,
      "sendTime": "2026-05-22T10:25:00"
    },
    {
      "msgId": 100048,
      "fromId": "user001",
      "toId": "user002",
      "content": "明天的会议记得参加",
      "msgType": 1,
      "status": 0,
      "sendTime": "2026-05-22T10:20:00"
    }
  ]
}
```

---

### 5.3 撤回单聊消息

- **接口名称**：撤回单聊消息
- **请求方式**：POST
- **请求URL**：`/api/private-chat/revoke`

#### 请求参数（Query）

| 字段         | 类型     | 必填  | 说明    |
| ---------- | ------ | --- | ----- |
| operatorId | String | 是   | 操作者ID |
| msgId      | Long   | 是   | 消息ID  |

#### 请求示例

```
POST /api/private-chat/revoke?operatorId=user001&msgId=100001
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

## 六、群组管理

基础路径：`/api/group`

### 6.1 获取所有群组

- **接口名称**：获取所有群组
- **请求方式**：GET
- **请求URL**：`/api/group/all`

#### 请求参数

无

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "groupId": "group001",
      "name": "项目交流群",
      "ownerId": "user001",
      "announcement": "欢迎加入",
      "maxMember": 200,
      "memberCount": 50,
      "createTime": "2026-05-01T08:00:00"
    }
  ]
}
```

#### 响应字段说明

| 字段           | 类型      | 说明    |
| ------------ | ------- | ----- |
| groupId      | String  | 群组ID  |
| name         | String  | 群名称   |
| ownerId      | String  | 群主ID  |
| announcement | String  | 群公告   |
| maxMember    | Integer | 最大成员数 |
| memberCount  | Integer | 当前成员数 |
| createTime   | String  | 创建时间  |

---

### 6.2 创建群组

- **接口名称**：创建群组
- **请求方式**：POST
- **请求URL**：`/api/group/create`

#### 请求参数（Body - JSON）

| 字段           | 类型             | 必填  | 说明       |
| ------------ | -------------- | --- | -------- |
| name         | String         | 是   | 群名称      |
| ownerId      | String         | 是   | 群主ID     |
| memberList   | List\<String\> | 否   | 初始成员ID列表 |
| announcement | String         | 否   | 群公告      |
| maxMember    | Integer        | 否   | 最大成员数    |

#### 请求示例

```json
{
  "name": "项目交流群",
  "ownerId": "user001",
  "memberList": ["user002", "user003"],
  "announcement": "欢迎加入项目交流群",
  "maxMember": 200
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "groupId": "group001",
    "name": "项目交流群",
    "ownerId": "user001",
    "announcement": "欢迎加入项目交流群",
    "maxMember": 200,
    "memberCount": 3,
    "createTime": "2026-05-22T10:30:00"
  }
}
```

---

### 6.3 获取群详细资料

- **接口名称**：获取群详细资料
- **请求方式**：GET
- **请求URL**：`/api/group/{groupId}`

#### 请求参数（Path）

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "groupId": "group001",
    "name": "项目交流群",
    "ownerId": "user001",
    "announcement": "欢迎加入",
    "maxMember": 200,
    "memberCount": 50,
    "createTime": "2026-05-01T08:00:00"
  }
}
```

---

### 6.4 获取群成员列表

- **接口名称**：获取群成员列表
- **请求方式**：GET
- **请求URL**：`/api/group/{groupId}/members`

#### 请求参数（Path）

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "userId": "user001",
      "role": 1,
      "nickname": "张三",
      "joinTime": "2026-05-01T08:00:00",
      "muteUntil": null
    },
    {
      "userId": "user002",
      "role": 3,
      "nickname": "李四",
      "joinTime": "2026-05-02T10:00:00",
      "muteUntil": null
    }
  ]
}
```

#### 响应字段说明

| 字段        | 类型      | 说明                         |
| --------- | ------- | -------------------------- |
| userId    | String  | 用户ID                       |
| role      | Integer | 群内角色，参考 GroupMemberRole 枚举 |
| nickname  | String  | 群内昵称                       |
| joinTime  | String  | 入群时间                       |
| muteUntil | String  | 禁言截止时间，null 表示未禁言          |

---

### 6.5 修改群基础资料

- **接口名称**：修改群基础资料
- **请求方式**：PUT
- **请求URL**：`/api/group/{groupId}/update`

#### 请求参数

**Path 参数：**

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

**Query 参数：**

| 字段           | 类型      | 必填  | 说明    |
| ------------ | ------- | --- | ----- |
| name         | String  | 否   | 群名称   |
| announcement | String  | 否   | 群公告   |
| maxMember    | Integer | 否   | 最大成员数 |

#### 请求示例

```
PUT /api/group/group001/update?name=新群名&announcement=新公告&maxMember=300
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.6 增加群成员（邀请入群）

- **接口名称**：增加群成员
- **请求方式**：POST
- **请求URL**：`/api/group/members/add`
- **权限**：任何群成员均可邀请好友加入
- **说明**：已在群内的用户会被自动跳过，不会重复添加

#### 请求参数（Body - JSON）

| 字段         | 类型             | 必填  | 说明        |
| ---------- | -------------- | --- | --------- |
| groupId    | String         | 是   | 群组ID      |
| memberList | List\<String\> | 是   | 新成员用户ID列表 |

#### 请求示例

```json
{
  "groupId": "group001",
  "memberList": ["user004", "user005"]
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.7 删除群成员（踢出成员）

- **接口名称**：删除群成员
- **请求方式**：POST
- **请求URL**：`/api/group/members/remove`
- **权限**：仅群主可操作
- **说明**：不可移除群主自己，传入群主 ID 会被自动过滤

#### 请求参数

**Query 参数：**

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

**Body 参数（JSON）：**

| 字段  | 类型             | 必填  | 说明         |
| --- | -------------- | --- | ---------- |
| -   | List\<String\> | 是   | 要移除的用户ID列表 |

#### 请求示例

```
POST /api/group/members/remove?groupId=group001

Body: ["user004", "user005"]
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.8 修改群成员资料

- **接口名称**：修改群成员资料
- **请求方式**：PUT
- **请求URL**：`/api/group/members/update`

#### 请求参数（Query）

| 字段       | 类型      | 必填  | 说明                         |
| -------- | ------- | --- | -------------------------- |
| groupId  | String  | 是   | 群组ID                       |
| userId   | String  | 是   | 成员用户ID                     |
| nickname | String  | 否   | 群内昵称                       |
| role     | Integer | 否   | 群内角色，参考 GroupMemberRole 枚举 |

#### 请求示例

```
PUT /api/group/members/update?groupId=group001&userId=user002&nickname=小李&role=2
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.9 解散群组

- **接口名称**：解散群组
- **请求方式**：POST
- **请求URL**：`/api/group/{groupId}/dismiss`

#### 请求参数

**Path 参数：**

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

**Query 参数：**

| 字段         | 类型     | 必填  | 说明            |
| ---------- | ------ | --- | ------------- |
| operatorId | String | 是   | 操作者ID（仅群主可解散） |

#### 请求示例

```
POST /api/group/group001/dismiss?operatorId=user001
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.10 获取用户加入的群组

- **接口名称**：获取用户加入的群组
- **请求方式**：GET
- **请求URL**：`/api/group/user/{userId}/groups`

#### 请求参数（Path）

| 字段     | 类型     | 必填  | 说明   |
| ------ | ------ | --- | ---- |
| userId | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "groupId": "group001",
      "name": "项目交流群",
      "ownerId": "user001",
      "announcement": "欢迎加入",
      "maxMember": 200,
      "memberCount": 50,
      "createTime": "2026-05-01T08:00:00"
    },
    {
      "groupId": "group002",
      "name": "技术讨论群",
      "ownerId": "user003",
      "announcement": "",
      "maxMember": 100,
      "memberCount": 30,
      "createTime": "2026-05-10T15:00:00"
    }
  ]
}
```

---

### 6.11 查询用户在群组中的身份

- **接口名称**：查询用户在群组中的身份
- **请求方式**：GET
- **请求URL**：`/api/group/{groupId}/user/{userId}/role`

#### 请求参数（Path）

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |
| userId  | String | 是   | 用户ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "userId": "user002",
    "role": 2,
    "nickname": "小李",
    "joinTime": "2026-05-02T10:00:00",
    "muteUntil": null
  }
}
```

---

### 6.12 批量禁言

- **接口名称**：批量禁言
- **请求方式**：POST
- **请求URL**：`/api/group/{groupId}/mute`

#### 请求参数

**Path 参数：**

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

**Query 参数：**

| 字段          | 类型   | 必填  | 说明       |
| ----------- | ---- | --- | -------- |
| muteMinutes | Long | 是   | 禁言时长（分钟） |

**Body 参数（JSON）：**

| 字段  | 类型             | 必填  | 说明         |
| --- | -------------- | --- | ---------- |
| -   | List\<String\> | 是   | 被禁言的用户ID列表 |

#### 请求示例

```
POST /api/group/group001/mute?muteMinutes=60

Body: ["user002", "user003"]
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.13 取消禁言

- **接口名称**：取消禁言
- **请求方式**：POST
- **请求URL**：`/api/group/{groupId}/unmute`

#### 请求参数

**Path 参数：**

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

**Body 参数（JSON）：**

| 字段  | 类型             | 必填  | 说明          |
| --- | -------------- | --- | ----------- |
| -   | List\<String\> | 是   | 取消禁言的用户ID列表 |

#### 请求示例

```
POST /api/group/group001/unmute

Body: ["user002", "user003"]
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.14 获取被禁言群成员列表

- **接口名称**：获取被禁言群成员列表
- **请求方式**：GET
- **请求URL**：`/api/group/{groupId}/muted-members`

#### 请求参数（Path）

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "userId": "user002",
      "role": 3,
      "nickname": "李四",
      "joinTime": "2026-05-02T10:00:00",
      "muteUntil": "2026-05-22T12:00:00"
    }
  ]
}
```

---

### 6.15 发送群消息

- **接口名称**：发送群消息
- **请求方式**：POST
- **请求URL**：`/api/group/message/send`

#### 请求参数（Body - JSON）

| 字段      | 类型      | 必填  | 说明                                 |
| ------- | ------- | --- | ---------------------------------- |
| groupId | String  | 是   | 群组ID                               |
| fromId  | String  | 是   | 发送者ID                              |
| content | String  | 是   | 消息内容（图片/音频/定位/分享类型可填描述或留空）         |
| msgType | Integer | 是   | 消息类型，参考 MessageType 枚举             |
| extra   | Object  | 否   | 消息附加信息，参考 MessageExtra 说明，非文本消息时携带 |

#### 请求示例

**文本消息：**

```json
{
  "groupId": "group001",
  "fromId": "user001",
  "content": "大家好！",
  "msgType": 1
}
```

**图片消息：**

```json
{
  "groupId": "group001",
  "fromId": "user001",
  "content": "[图片]",
  "msgType": 2,
  "extra": {
    "imageUrl": "https://cos.example.com/image/20260522/abc123.jpg",
    "thumbnailUrl": "https://cos.example.com/image/20260522/abc123_thumb.jpg",
    "imageWidth": 1920,
    "imageHeight": 1080,
    "fileSize": 1048576
  }
}
```

**定位消息：**

```json
{
  "groupId": "group001",
  "fromId": "user001",
  "content": "[位置]",
  "msgType": 6,
  "extra": {
    "latitude": 31.2304,
    "longitude": 121.4737,
    "address": "上海市黄浦区人民广场",
    "poiName": "人民广场"
  }
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "msgId": 200001,
    "fromId": "user001",
    "toId": "group001",
    "content": "大家好！",
    "msgType": 1,
    "extra": null,
    "status": 0,
    "sendTime": "2026-05-22T10:30:00"
  }
}
```

---

### 6.16 撤回群消息

- **接口名称**：撤回群消息
- **请求方式**：POST
- **请求URL**：`/api/group/message/revoke`

#### 请求参数（Query）

| 字段         | 类型     | 必填  | 说明    |
| ---------- | ------ | --- | ----- |
| operatorId | String | 是   | 操作者ID |
| msgId      | Long   | 是   | 消息ID  |

#### 请求示例

```
POST /api/group/message/revoke?operatorId=user001&msgId=200001
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.17 删除指定用户的群消息

- **接口名称**：删除指定用户的群消息
- **请求方式**：DELETE
- **请求URL**：`/api/group/message/delete-user-messages`

#### 请求参数（Query）

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |
| userId  | String | 是   | 用户ID |

#### 请求示例

```
DELETE /api/group/message/delete-user-messages?groupId=group001&userId=user002
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```

---

### 6.18 拉取群历史消息

- **接口名称**：拉取群历史消息
- **请求方式**：GET
- **请求URL**：`/api/group/{groupId}/messages`

#### 请求参数

**Path 参数：**

| 字段      | 类型     | 必填  | 说明   |
| ------- | ------ | --- | ---- |
| groupId | String | 是   | 群组ID |

**Query 参数：**

| 字段        | 类型      | 必填  | 说明                              |
| --------- | ------- | --- | ------------------------------- |
| lastMsgId | Long    | 否   | 上次拉取的最后一条消息ID，用于分页，不传则从最新消息开始拉取 |
| limit     | Integer | 否   | 拉取条数，默认20                       |

#### 请求示例

```
GET /api/group/group001/messages?lastMsgId=200050&limit=20
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "msgId": 200049,
      "fromId": "user002",
      "toId": "group001",
      "content": "收到，谢谢",
      "msgType": 1,
      "status": 0,
      "sendTime": "2026-05-22T10:25:00"
    },
    {
      "msgId": 200048,
      "fromId": "user001",
      "toId": "group001",
      "content": "明天开会",
      "msgType": 1,
      "status": 0,
      "sendTime": "2026-05-22T10:20:00"
    }
  ]
}
```

---

## 附录：消息附加信息（MessageExtra）说明

当消息类型为图片、语音、定位或分享时，需在请求体的 `extra` 字段中携带对应的附加信息。不同消息类型所使用的字段不同，无关字段无需传递。

### 字段列表

| 字段            | 类型      | 适用消息类型 | 说明         |
| ------------- | ------- | ------ | ---------- |
| imageUrl      | String  | 图片（2）  | 图片原图访问URL  |
| thumbnailUrl  | String  | 图片（2）  | 缩略图URL（可选） |
| imageWidth    | Integer | 图片（2）  | 图片宽度（像素）   |
| imageHeight   | Integer | 图片（2）  | 图片高度（像素）   |
| fileSize      | Long    | 图片（2）  | 文件大小（字节）   |
| audioUrl      | String  | 语音（4）  | 音频文件访问URL  |
| duration      | Integer | 语音（4）  | 音频时长（秒）    |
| latitude      | Double  | 定位（6）  | 纬度         |
| longitude     | Double  | 定位（6）  | 经度         |
| address       | String  | 定位（6）  | 地址描述       |
| poiName       | String  | 定位（6）  | POI名称（兴趣点） |
| shareTitle    | String  | 分享（7）  | 分享卡片标题     |
| shareDesc     | String  | 分享（7）  | 分享卡片描述     |
| shareUrl      | String  | 分享（7）  | 分享链接地址     |
| shareThumbUrl | String  | 分享（7）  | 分享卡片缩略图URL |

### 各消息类型示例

**图片消息 extra：**

```json
{
  "imageUrl": "https://cos.example.com/image/20260522/abc123.jpg",
  "thumbnailUrl": "https://cos.example.com/image/20260522/abc123_thumb.jpg",
  "imageWidth": 1080,
  "imageHeight": 720,
  "fileSize": 204800
}
```

**语音消息 extra：**

```json
{
  "audioUrl": "https://cos.example.com/audio/20260522/def456.mp3",
  "duration": 15
}
```

**定位消息 extra：**

```json
{
  "latitude": 39.9042,
  "longitude": 116.4074,
  "address": "北京市东城区天安门广场",
  "poiName": "天安门广场"
}
```

**分享消息 extra：**

```json
{
  "shareTitle": "Jovis IM - 高性能即时通讯框架",
  "shareDesc": "基于 Netty + Spring Boot 构建的 IM 服务端",
  "shareUrl": "https://example.com/jovis",
  "shareThumbUrl": "https://example.com/jovis/logo.png"
}
```

---

## 七、回调

基础路径：`/callback`

### 7.1 接收回调事件

- **接口名称**：接收回调事件
- **请求方式**：POST
- **请求URL**：`/callback/receive`

> 此接口用于服务端向业务后台推送事件回调。当 IM 系统中发生特定事件（如用户上线、消息发送等）时，系统会向配置的回调地址发送事件通知。

#### 请求参数（Body - JSON）

| 字段        | 类型                    | 必填  | 说明                      |
| --------- | --------------------- | --- | ----------------------- |
| type      | String                | 是   | 回调类型，参考 CallbackType 枚举 |
| timestamp | String                | 否   | 事件时间戳                   |
| data      | Map\<String, Object\> | 否   | 事件数据，内容因回调类型而异          |

#### 请求示例

```json
{
  "type": "PRIVATE_MESSAGE_SENT",
  "timestamp": "2026-05-22T10:30:00",
  "data": {
    "fromId": "user001",
    "toId": "user002",
    "msgId": 100001,
    "content": "你好！"
  }
}
```

#### 响应示例

```json
{
  "code": 0,
  "message": "success",
  "data": null
}
```
