import Database from '@tauri-apps/plugin-sql'

let db: Database | null = null
let currentUserId: number | null = null

// 数据库初始化（每个用户独立数据库文件）
export const initDatabase = async (userId?: number): Promise<void> => {
  // 如果传入了新的 userId 且与当前不同，需要切换数据库
  if (userId && currentUserId !== userId) {
    await closeDatabase()
  }

  if (db && (!userId || currentUserId === userId)) return

  // 使用用户 ID 创建独立的数据库文件，确保数据隔离
  const dbName = userId ? `im_client_${userId}.db` : 'im_client.db'
  currentUserId = userId || null

  // 使用 SQLite，数据库文件存储在应用数据目录
  db = await Database.load(`sqlite:${dbName}`)

  // 创建表结构
  await createTables()

  console.log(`Database initialized for user: ${userId || 'anonymous'}`)
}

// 获取当前用户 ID
export const getCurrentDbUserId = (): number | null => currentUserId

// 创建表结构
const createTables = async (): Promise<void> => {
  if (!db) throw new Error('Database not initialized')

  // 消息表
  await db.execute(`
    CREATE TABLE IF NOT EXISTS messages (
      id INTEGER PRIMARY KEY,
      conversation_id INTEGER NOT NULL,
      sender_id INTEGER NOT NULL,
      sender_name TEXT,
      sender_avatar TEXT,
      type TEXT NOT NULL,
      content TEXT,
      reply_to_id INTEGER,
      at_user_ids TEXT,
      status TEXT,
      send_time TEXT NOT NULL,
      created_at TEXT DEFAULT CURRENT_TIMESTAMP,
      updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )
  `)

  // 创建索引
  await db.execute(`
    CREATE INDEX IF NOT EXISTS idx_messages_conversation
    ON messages(conversation_id, send_time DESC)
  `)

  await db.execute(`
    CREATE INDEX IF NOT EXISTS idx_messages_content
    ON messages(content)
  `)

  // 会话表（用于缓存会话信息）
  await db.execute(`
    CREATE TABLE IF NOT EXISTS conversations (
      id INTEGER PRIMARY KEY,
      type TEXT NOT NULL,
      name TEXT,
      avatar TEXT,
      target_id INTEGER,
      last_message_id INTEGER,
      last_message_time TEXT,
      unread_count INTEGER DEFAULT 0,
      is_pinned INTEGER DEFAULT 0,
      is_muted INTEGER DEFAULT 0,
      updated_at TEXT DEFAULT CURRENT_TIMESTAMP
    )
  `)

  console.log('Database tables created successfully')
}

// 获取数据库实例
export const getDatabase = (): Database => {
  if (!db) throw new Error('Database not initialized')
  return db
}

// 关闭数据库
export const closeDatabase = async (): Promise<void> => {
  if (db) {
    await db.close()
    db = null
  }
}

// ==================== 消息操作 ====================

export interface LocalMessage {
  id: number
  conversation_id: number
  sender_id: number
  sender_name?: string
  sender_avatar?: string
  type: string
  content?: string
  reply_to_id?: number
  at_user_ids?: string
  status?: string
  send_time: string
}

// 批量保存消息
export const saveMessages = async (messages: LocalMessage[]): Promise<void> => {
  if (!db || messages.length === 0) return

  for (const msg of messages) {
    await db.execute(
      `INSERT OR REPLACE INTO messages
       (id, conversation_id, sender_id, sender_name, sender_avatar, type, content, reply_to_id, at_user_ids, status, send_time, updated_at)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)`,
      [
        msg.id,
        msg.conversation_id,
        msg.sender_id,
        msg.sender_name || null,
        msg.sender_avatar || null,
        msg.type,
        msg.content || null,
        msg.reply_to_id || null,
        msg.at_user_ids || null,
        msg.status || null,
        msg.send_time
      ]
    )
  }
}

// 保存单条消息
export const saveMessage = async (msg: LocalMessage): Promise<void> => {
  await saveMessages([msg])
}

// 获取会话消息（分页）
export const getLocalMessages = async (
  conversationId: number,
  options: { beforeMessageId?: number; limit?: number } = {}
): Promise<LocalMessage[]> => {
  if (!db) return []

  const { beforeMessageId, limit = 50 } = options

  let query = `SELECT * FROM messages WHERE conversation_id = ?`
  const params: any[] = [conversationId]

  if (beforeMessageId) {
    query += ` AND id < ?`
    params.push(beforeMessageId)
  }

  query += ` ORDER BY id DESC LIMIT ?`
  params.push(limit)

  const results = await db.select<LocalMessage[]>(query, params)
  return results.reverse() // 按时间正序返回
}

// 带字符串 ID 的本地消息类型
export interface LocalMessageWithStrId extends Omit<LocalMessage, 'id' | 'conversation_id' | 'sender_id' | 'reply_to_id'> {
  id: string
  conversation_id: string
  sender_id: string
  reply_to_id?: string
}

// 获取以指定消息为中心的上下文消息
export const getMessagesAroundTarget = async (
  conversationId: number | string,
  targetMessageId: number | string,
  options: { beforeCount?: number; afterCount?: number } = {}
): Promise<{ messages: LocalMessageWithStrId[]; targetIndex: number }> => {
  if (!db) return { messages: [], targetIndex: -1 }

  const { beforeCount = 25, afterCount = 25 } = options
  const targetIdStr = String(targetMessageId)
  const convIdStr = String(conversationId)

  const selectFields = `
    CAST(id AS TEXT) as id,
    CAST(conversation_id AS TEXT) as conversation_id,
    CAST(sender_id AS TEXT) as sender_id,
    sender_name,
    sender_avatar,
    type,
    content,
    CAST(reply_to_id AS TEXT) as reply_to_id,
    at_user_ids,
    status,
    send_time
  `

  // 先获取目标消息本身
  const targetMessages = await db.select<LocalMessageWithStrId[]>(
    `SELECT ${selectFields} FROM messages
     WHERE CAST(conversation_id AS TEXT) = ? AND CAST(id AS TEXT) = ?`,
    [convIdStr, targetIdStr]
  )

  // 如果找不到目标消息，返回空
  if (targetMessages.length === 0) {
    console.log('[getMessagesAroundTarget] 目标消息不存在:', targetIdStr)
    return { messages: [], targetIndex: -1 }
  }

  // 获取目标消息之前的消息（使用 send_time 比较，更可靠）
  const targetSendTime = targetMessages[0].send_time
  const beforeMessages = await db.select<LocalMessageWithStrId[]>(
    `SELECT ${selectFields} FROM messages
     WHERE CAST(conversation_id AS TEXT) = ?
       AND (send_time < ? OR (send_time = ? AND CAST(id AS TEXT) < ?))
     ORDER BY send_time DESC, id DESC LIMIT ?`,
    [convIdStr, targetSendTime, targetSendTime, targetIdStr, beforeCount]
  )

  // 获取目标消息之后的消息
  const afterMessages = await db.select<LocalMessageWithStrId[]>(
    `SELECT ${selectFields} FROM messages
     WHERE CAST(conversation_id AS TEXT) = ?
       AND (send_time > ? OR (send_time = ? AND CAST(id AS TEXT) > ?))
     ORDER BY send_time ASC, id ASC LIMIT ?`,
    [convIdStr, targetSendTime, targetSendTime, targetIdStr, afterCount]
  )

  // 合并并排序（按时间和 ID 正序）
  const allMessages = [
    ...beforeMessages.reverse(),
    ...targetMessages,
    ...afterMessages
  ]

  // 找到目标消息的索引
  const targetIndex = allMessages.findIndex(m => m.id === targetIdStr)

  return { messages: allMessages, targetIndex }
}

// 搜索消息（返回字符串 ID 版本，避免大整数精度丢失）
export const searchLocalMessages = async (
  keyword: string,
  options: {
    conversationId?: number | string
    messageType?: string
    limit?: number
  } = {}
): Promise<LocalMessageWithStrId[]> => {
  if (!db) return []

  const { conversationId, messageType, limit = 100 } = options
  const trimmedKeyword = keyword.trim()

  // 如果没有关键词也没有筛选条件，返回空
  if (!trimmedKeyword && !messageType && !conversationId) return []

  const conditions: string[] = []
  const params: any[] = []

  // 关键词搜索（可选）
  if (trimmedKeyword) {
    conditions.push(`content LIKE ?`)
    params.push(`%${trimmedKeyword}%`)
  }

  // 会话 ID 筛选（可选）
  if (conversationId) {
    conditions.push(`CAST(conversation_id AS TEXT) = ?`)
    params.push(String(conversationId))
  }

  // 消息类型筛选（可选）
  if (messageType) {
    conditions.push(`type = ?`)
    params.push(messageType)
  }

  const selectFields = `
    CAST(id AS TEXT) as id,
    CAST(conversation_id AS TEXT) as conversation_id,
    CAST(sender_id AS TEXT) as sender_id,
    sender_name,
    sender_avatar,
    type,
    content,
    CAST(reply_to_id AS TEXT) as reply_to_id,
    at_user_ids,
    status,
    send_time
  `

  const whereClause = conditions.length > 0 ? `WHERE ${conditions.join(' AND ')}` : ''
  const query = `SELECT ${selectFields} FROM messages ${whereClause} ORDER BY send_time DESC LIMIT ?`
  params.push(limit)

  return await db.select<LocalMessageWithStrId[]>(query, params)
}

// 按会话搜索消息（返回每个会话的匹配数量和预览）
// 注意：使用字符串作为 Map 的键，避免大整数精度丢失问题
export const searchMessagesByConversation = async (
  keyword: string
): Promise<Map<string, { count: number; preview: string; latestTime: string }>> => {
  if (!db || !keyword.trim()) return new Map()

  // 使用 CAST 将 conversation_id 转为字符串，避免 JavaScript 大整数精度问题
  const results = await db.select<{
    conversation_id_str: string
    count: number
    preview: string
    latest_time: string
    msg_type: string
  }[]>(
    `SELECT
      CAST(conversation_id AS TEXT) as conversation_id_str,
      COUNT(*) as count,
      (SELECT content FROM messages m2
       WHERE m2.conversation_id = messages.conversation_id
       AND m2.content LIKE ?
       ORDER BY m2.send_time DESC LIMIT 1) as preview,
      (SELECT type FROM messages m3
       WHERE m3.conversation_id = messages.conversation_id
       AND m3.content LIKE ?
       ORDER BY m3.send_time DESC LIMIT 1) as msg_type,
      MAX(send_time) as latest_time
     FROM messages
     WHERE content LIKE ?
     GROUP BY conversation_id
     ORDER BY latest_time DESC`,
    [`%${keyword}%`, `%${keyword}%`, `%${keyword}%`]
  )

  const map = new Map<string, { count: number; preview: string; latestTime: string }>()
  for (const row of results) {
    // 根据消息类型生成预览文本
    let preview = row.preview || ''
    if (row.msg_type === 'CODE') {
      try {
        const parsed = JSON.parse(preview)
        preview = `[代码] ${parsed.title || parsed.language || ''}`
      } catch {
        preview = '[代码片段]'
      }
    } else if (row.msg_type === 'IMAGE') {
      preview = '[图片]'
    } else if (row.msg_type === 'FILE') {
      try {
        const parsed = JSON.parse(preview)
        preview = `[文件] ${parsed.name || ''}`
      } catch {
        preview = '[文件]'
      }
    }

    // 直接使用从数据库返回的字符串形式 ID
    map.set(row.conversation_id_str, {
      count: row.count,
      preview: preview,
      latestTime: row.latest_time
    })
  }
  return map
}

// 获取会话最新消息ID
export const getLatestMessageId = async (conversationId: number): Promise<number | null> => {
  if (!db) return null

  const results = await db.select<{ id: number }[]>(
    `SELECT id FROM messages WHERE conversation_id = ? ORDER BY id DESC LIMIT 1`,
    [conversationId]
  )

  return results.length > 0 ? results[0].id : null
}

// 获取会话消息数量
export const getMessageCount = async (conversationId: number): Promise<number> => {
  if (!db) return 0

  const results = await db.select<{ count: number }[]>(
    `SELECT COUNT(*) as count FROM messages WHERE conversation_id = ?`,
    [conversationId]
  )

  return results.length > 0 ? results[0].count : 0
}

// 删除会话所有消息
export const deleteConversationMessages = async (conversationId: number): Promise<void> => {
  if (!db) return

  await db.execute(
    `DELETE FROM messages WHERE conversation_id = ?`,
    [conversationId]
  )
}

// 清空所有本地数据
export const clearAllData = async (): Promise<void> => {
  if (!db) return

  await db.execute(`DELETE FROM messages`)
  await db.execute(`DELETE FROM conversations`)
}
