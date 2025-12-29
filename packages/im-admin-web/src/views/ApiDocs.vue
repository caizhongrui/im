<template>
  <div class="page api-docs-page">
    <div class="page-header">
      <h1 class="page-title">API 文档</h1>
      <div class="page-description">开放平台 API 接口文档，提供完整的接口说明和调用示例</div>
    </div>

    <div class="docs-layout">
      <!-- 左侧导航 -->
      <div class="docs-sidebar">
        <div class="sidebar-section">
          <div class="sidebar-title">快速开始</div>
          <div
            v-for="item in navItems.quickStart"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">OAuth 2.0</div>
          <div
            v-for="item in navItems.oauth"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">客户端管理</div>
          <div
            v-for="item in navItems.client"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">Webhook</div>
          <div
            v-for="item in navItems.webhook"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">API 统计</div>
          <div
            v-for="item in navItems.stats"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">用户管理</div>
          <div
            v-for="item in navItems.user"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">群组管理</div>
          <div
            v-for="item in navItems.group"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>

        <div class="sidebar-section">
          <div class="sidebar-title">消息管理</div>
          <div
            v-for="item in navItems.message"
            :key="item.id"
            class="sidebar-item"
            :class="{ active: activeSection === item.id }"
            @click="scrollToSection(item.id)"
          >
            {{ item.label }}
          </div>
        </div>
      </div>

      <!-- 右侧内容 -->
      <div class="docs-content" ref="contentRef">
        <!-- ==================== 快速开始 ==================== -->

        <!-- 概述 -->
        <section id="overview" class="doc-section">
          <h2>概述</h2>
          <p>IM 开放平台提供了一套完整的 RESTful API，允许第三方应用接入即时通讯能力。</p>

          <div class="info-box">
            <div class="info-title">API 基础地址</div>
            <code class="base-url">{{ baseUrl }}</code>
          </div>

          <h3>主要功能</h3>
          <ul>
            <li><strong>OAuth 2.0 认证</strong> - 安全的用户授权机制，支持授权码模式和客户端凭证模式</li>
            <li><strong>客户端管理</strong> - 创建和管理接入应用</li>
            <li><strong>Webhook 推送</strong> - 实时事件通知</li>
            <li><strong>API 统计</strong> - 调用量和性能监控</li>
          </ul>

          <h3>请求格式</h3>
          <ul>
            <li>所有请求使用 <code>Content-Type: application/json</code></li>
            <li>字符编码统一使用 <code>UTF-8</code></li>
            <li>时间格式使用 ISO 8601：<code>YYYY-MM-DDTHH:mm:ss</code></li>
          </ul>

          <h3>响应格式</h3>
          <p>除 OAuth token 接口外，所有 API 响应都遵循统一格式：</p>
          <CodeBlock :code="responseFormat" />
        </section>

        <!-- 认证方式 -->
        <section id="auth" class="doc-section">
          <h2>认证方式</h2>
          <p>开放平台采用 OAuth 2.0 标准认证，支持以下授权模式：</p>

          <div class="auth-modes">
            <div class="auth-mode">
              <h4>1. 授权码模式 (Authorization Code)</h4>
              <p>适用于有服务器的 Web 应用，安全性最高。</p>
              <ol>
                <li>引导用户到授权页面进行授权</li>
                <li>用户同意授权后，获取授权码 (code)</li>
                <li>使用授权码换取访问令牌 (access_token)</li>
              </ol>
            </div>

            <div class="auth-mode">
              <h4>2. 客户端凭证模式 (Client Credentials)</h4>
              <p>适用于服务端到服务端的通信，无需用户参与。</p>
              <ol>
                <li>使用 client_id 和 client_secret 直接获取令牌</li>
                <li>令牌权限受限于客户端申请的 scope</li>
              </ol>
            </div>
          </div>

          <h3>请求头认证</h3>
          <p>需要认证的 API 请求需要在请求头中携带访问令牌：</p>
          <CodeBlock code="Authorization: Bearer <access_token>" lang="http" />
        </section>

        <!-- 错误处理 -->
        <section id="errors" class="doc-section">
          <h2>错误码</h2>
          <p>当请求发生错误时，API 会返回相应的错误码和错误信息。</p>

          <h3>错误响应格式</h3>
          <CodeBlock :code="errorResponseFormat" />

          <h3>常见错误码</h3>
          <el-table :data="errorCodes" border size="small">
            <el-table-column prop="code" label="错误码" width="100" />
            <el-table-column prop="message" label="错误信息" width="200" />
            <el-table-column prop="description" label="说明" />
          </el-table>
        </section>

        <!-- ==================== OAuth 2.0 ==================== -->

        <!-- 获取授权码 -->
        <section id="oauth-authorize" class="doc-section">
          <h2>获取授权码</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/oauth/authorize</code>
              <span class="auth-badge">需要用户登录</span>
            </div>
            <p class="endpoint-desc">用户授权后生成授权码，用于后续换取访问令牌。</p>

            <h4>请求参数</h4>
            <el-table :data="authorizeParams" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock :code="authorizeRequestExample" />

            <h4>响应示例</h4>
            <CodeBlock :code="authorizeResponseExample" />
          </div>
        </section>

        <!-- 获取访问令牌 -->
        <section id="oauth-token" class="doc-section">
          <h2>获取访问令牌</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/oauth/token</code>
            </div>
            <p class="endpoint-desc">使用授权码或客户端凭证获取访问令牌。此接口直接返回 token 对象，不使用统一响应格式。</p>

            <h4>请求参数</h4>
            <el-table :data="tokenParams" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>授权码模式请求</h4>
            <CodeBlock :code="tokenAuthCodeRequest" />

            <h4>客户端凭证模式请求</h4>
            <CodeBlock :code="tokenClientCredRequest" />

            <h4>响应示例</h4>
            <p class="note">注意：响应字段使用 snake_case 命名</p>
            <CodeBlock :code="tokenResponseExample" />
          </div>
        </section>

        <!-- 刷新令牌 -->
        <section id="oauth-refresh" class="doc-section">
          <h2>刷新访问令牌</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/oauth/token</code>
            </div>
            <p class="endpoint-desc">使用 refresh_token 获取新的访问令牌。</p>

            <h4>请求示例</h4>
            <CodeBlock :code="refreshTokenRequest" />

            <h4>响应示例</h4>
            <CodeBlock :code="tokenResponseExample" />
          </div>
        </section>

        <!-- 撤销令牌 -->
        <section id="oauth-revoke" class="doc-section">
          <h2>撤销令牌</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/oauth/revoke</code>
            </div>
            <p class="endpoint-desc">撤销指定的访问令牌或刷新令牌。</p>

            <h4>请求参数</h4>
            <el-table :data="[{ name: 'token', type: 'string', required: true, description: '要撤销的令牌（access_token 或 refresh_token）' }]" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span class="text-required">是</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock code="POST /oauth/revoke?token=eyJhbGciOiJIUzM4NCJ9..." lang="http" />

            <h4>响应示例</h4>
            <CodeBlock :code="successResponse" />
          </div>
        </section>

        <!-- 撤销用户授权 -->
        <section id="oauth-revoke-user" class="doc-section">
          <h2>撤销用户授权</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/oauth/revoke/user</code>
              <span class="auth-badge">需要用户登录</span>
            </div>
            <p class="endpoint-desc">撤销当前用户对指定应用的所有授权。</p>

            <h4>请求参数</h4>
            <el-table :data="[{ name: 'clientId', type: 'string', required: true, description: '要撤销授权的客户端 ID' }]" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default>
                  <span class="text-required">是</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock code="POST /oauth/revoke/user?clientId=app_xxxxxxxxxxxx" lang="http" />
          </div>
        </section>

        <!-- ==================== 客户端管理 ==================== -->

        <!-- 创建客户端 -->
        <section id="client-create" class="doc-section">
          <h2>创建客户端</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/api/oauth/clients</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">创建新的 OAuth 客户端应用。创建成功后会返回 clientSecret，请妥善保存，后续不再显示。</p>

            <h4>请求参数</h4>
            <el-table :data="createClientParams" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="100" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock :code="createClientRequest" />

            <h4>响应示例</h4>
            <CodeBlock :code="createClientResponse" />
          </div>
        </section>

        <!-- 获取客户端列表 -->
        <section id="client-list" class="doc-section">
          <h2>获取客户端列表</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取当前用户创建的所有客户端应用列表。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="clientListResponse" />
          </div>
        </section>

        <!-- 获取客户端详情 -->
        <section id="client-detail" class="doc-section">
          <h2>获取客户端详情</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取指定客户端的详细信息。</p>

            <h4>路径参数</h4>
            <el-table :data="[{ name: 'clientId', type: 'string', required: true, description: '客户端 ID' }]" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </section>

        <!-- 更新客户端 -->
        <section id="client-update" class="doc-section">
          <h2>更新客户端</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge put">PUT</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">更新客户端应用信息，参数与创建接口相同。</p>
          </div>
        </section>

        <!-- 重置密钥 -->
        <section id="client-reset" class="doc-section">
          <h2>重置客户端密钥</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/reset-secret</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">重置客户端密钥。重置后旧密钥立即失效，新密钥仅在响应中返回一次。</p>

            <h4>响应说明</h4>
            <p>响应中会包含新的 <code>clientSecret</code> 字段。</p>
          </div>
        </section>

        <!-- 删除客户端 -->
        <section id="client-delete" class="doc-section">
          <h2>删除客户端</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge delete">DELETE</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">删除客户端应用。删除后，该应用的所有令牌和 Webhook 配置都将被清除。</p>
          </div>
        </section>

        <!-- 获取客户端配额 -->
        <section id="client-quotas" class="doc-section">
          <h2>获取客户端配额</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/quotas</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取客户端的 API 调用配额信息。</p>
          </div>
        </section>

        <!-- 获取客户端权限范围 -->
        <section id="client-scopes" class="doc-section">
          <h2>获取客户端权限范围</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/scopes</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取客户端已申请的权限范围列表。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="scopesResponse" />
          </div>
        </section>

        <!-- ==================== Webhook ==================== -->

        <!-- 创建 Webhook -->
        <section id="webhook-create" class="doc-section">
          <h2>创建 Webhook</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">为客户端创建 Webhook 配置。创建成功后会返回签名密钥 (secret)，请妥善保存。</p>

            <h4>请求参数</h4>
            <el-table :data="webhookParams" border size="small">
              <el-table-column prop="name" label="参数名" width="120" />
              <el-table-column prop="type" label="类型" width="100" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="default" label="默认值" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock :code="webhookCreateRequest" />

            <h4>响应示例</h4>
            <CodeBlock :code="webhookCreateResponse" />
          </div>
        </section>

        <!-- 获取 Webhook 列表 -->
        <section id="webhook-list" class="doc-section">
          <h2>获取 Webhook 列表</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取客户端的所有 Webhook 配置列表。</p>
          </div>
        </section>

        <!-- 更新 Webhook -->
        <section id="webhook-update" class="doc-section">
          <h2>更新 Webhook</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge put">PUT</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks/{webhookId}</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">更新 Webhook 配置，参数与创建接口相同。</p>
          </div>
        </section>

        <!-- 删除 Webhook -->
        <section id="webhook-delete" class="doc-section">
          <h2>删除 Webhook</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge delete">DELETE</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks/{webhookId}</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">删除指定的 Webhook 配置。</p>
          </div>
        </section>

        <!-- 重置 Webhook 密钥 -->
        <section id="webhook-reset" class="doc-section">
          <h2>重置 Webhook 密钥</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks/{webhookId}/reset-secret</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">重置 Webhook 签名密钥。重置后旧密钥立即失效。</p>
          </div>
        </section>

        <!-- 测试 Webhook -->
        <section id="webhook-test" class="doc-section">
          <h2>测试 Webhook</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks/{webhookId}/test</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">发送测试事件到 Webhook 地址，验证配置是否正确。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="webhookTestResponse" />
          </div>
        </section>

        <!-- 获取可订阅事件 -->
        <section id="webhook-events" class="doc-section">
          <h2>事件类型列表</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/webhooks/events</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取可订阅的事件类型列表。</p>
          </div>

          <h3>支持的事件类型</h3>
          <el-table :data="webhookEvents" border size="small">
            <el-table-column prop="event" label="事件类型" width="200" />
            <el-table-column prop="description" label="描述" />
          </el-table>

          <h3>事件负载格式</h3>
          <CodeBlock :code="webhookPayloadExample" />
        </section>

        <!-- Webhook 签名验证 -->
        <section id="webhook-signature" class="doc-section">
          <h2>Webhook 签名验证</h2>
          <p>为确保 Webhook 请求来自可信来源，每个请求都包含签名信息。</p>

          <h3>签名请求头</h3>
          <CodeBlock :code="webhookSignatureHeaders" lang="http" />

          <h3>验证步骤</h3>
          <ol>
            <li>获取请求头中的 <code>X-Webhook-Timestamp</code> 和 <code>X-Webhook-Signature</code></li>
            <li>构造待签名字符串：<code>timestamp.payload</code>（timestamp 和请求体用 . 连接）</li>
            <li>使用 Webhook Secret 进行 HMAC-SHA256 签名</li>
            <li>比较计算的签名与请求头中的签名是否一致</li>
            <li>（可选）检查 timestamp 防止重放攻击，建议拒绝超过 5 分钟的请求</li>
          </ol>

          <h3>验证代码示例</h3>

          <h4>Java</h4>
          <CodeBlock :code="signatureJavaCode" lang="java" />

          <h4>Node.js</h4>
          <CodeBlock :code="signatureNodeCode" lang="javascript" />

          <h4>Python</h4>
          <CodeBlock :code="signaturePythonCode" lang="python" />
        </section>

        <!-- ==================== API 统计 ==================== -->

        <!-- 统计概览 -->
        <section id="stats-overview" class="doc-section">
          <h2>获取 API 统计</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/stats</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取客户端的 API 调用统计信息。</p>

            <h4>请求参数</h4>
            <el-table :data="statsParams" border size="small">
              <el-table-column prop="name" label="参数名" width="120" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="default" label="默认值" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>响应示例</h4>
            <CodeBlock :code="statsResponse" />
          </div>
        </section>

        <!-- 按时间范围统计 -->
        <section id="stats-range" class="doc-section">
          <h2>按时间范围统计</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/stats/range</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取指定时间范围内的 API 调用统计。</p>

            <h4>请求参数</h4>
            <el-table :data="statsRangeParams" border size="small">
              <el-table-column prop="name" label="参数名" width="120" />
              <el-table-column prop="type" label="类型" width="100" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock code="GET /api/oauth/clients/{clientId}/stats/range?startTime=2024-01-01T00:00:00&endTime=2024-01-31T23:59:59" lang="http" />
          </div>
        </section>

        <!-- 调用日志 -->
        <section id="stats-logs" class="doc-section">
          <h2>获取调用日志</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/api/oauth/clients/{clientId}/stats/logs</code>
              <span class="auth-badge">需要认证</span>
            </div>
            <p class="endpoint-desc">获取客户端的 API 调用日志明细。</p>

            <h4>请求参数</h4>
            <el-table :data="logsParams" border size="small">
              <el-table-column prop="name" label="参数名" width="100" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="default" label="默认值" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>响应示例</h4>
            <CodeBlock :code="logsResponse" />
          </div>
        </section>

        <!-- ==================== 用户管理 ==================== -->

        <!-- 创建用户 -->
        <section id="user-create" class="doc-section">
          <h2>创建用户</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/users</code>
              <span class="auth-badge">需要 scope: user:write</span>
            </div>
            <p class="endpoint-desc">创建新用户账号。</p>

            <h4>请求参数</h4>
            <el-table :data="createUserParams" border size="small">
              <el-table-column prop="name" label="参数名" width="120" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock :code="createUserRequest" />

            <h4>响应示例</h4>
            <CodeBlock :code="userResponse" />
          </div>
        </section>

        <!-- 获取用户 -->
        <section id="user-get" class="doc-section">
          <h2>获取用户信息</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/users/{userId}</code>
              <span class="auth-badge">需要 scope: user:read</span>
            </div>
            <p class="endpoint-desc">根据用户 ID 获取用户信息。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="userResponse" />
          </div>
        </section>

        <!-- 根据用户名获取用户 -->
        <section id="user-get-by-username" class="doc-section">
          <h2>根据用户名获取用户</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/users/username/{username}</code>
              <span class="auth-badge">需要 scope: user:read</span>
            </div>
            <p class="endpoint-desc">根据用户名获取用户信息。</p>
          </div>
        </section>

        <!-- 搜索用户 -->
        <section id="user-search" class="doc-section">
          <h2>搜索用户</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/users/search</code>
              <span class="auth-badge">需要 scope: user:read</span>
            </div>
            <p class="endpoint-desc">根据关键字搜索用户。</p>

            <h4>请求参数</h4>
            <el-table :data="searchUserParams" border size="small">
              <el-table-column prop="name" label="参数名" width="100" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="default" label="默认值" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </section>

        <!-- 更新用户 -->
        <section id="user-update" class="doc-section">
          <h2>更新用户信息</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge put">PUT</span>
              <code class="endpoint-path">/open/api/users/{userId}</code>
              <span class="auth-badge">需要 scope: user:write</span>
            </div>
            <p class="endpoint-desc">更新用户信息。</p>

            <h4>请求参数</h4>
            <el-table :data="updateUserParams" border size="small">
              <el-table-column prop="name" label="参数名" width="100" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </section>

        <!-- 禁用/启用用户 -->
        <section id="user-status" class="doc-section">
          <h2>禁用/启用用户</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/users/{userId}/disable</code>
              <span class="auth-badge">需要 scope: user:write</span>
            </div>
            <p class="endpoint-desc">禁用指定用户，禁用后用户无法登录。</p>
          </div>

          <div class="endpoint-card" style="margin-top: 12px;">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/users/{userId}/enable</code>
              <span class="auth-badge">需要 scope: user:write</span>
            </div>
            <p class="endpoint-desc">启用已禁用的用户。</p>
          </div>
        </section>

        <!-- 重置密码 -->
        <section id="user-reset-password" class="doc-section">
          <h2>重置用户密码</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/users/{userId}/reset-password</code>
              <span class="auth-badge">需要 scope: user:write</span>
            </div>
            <p class="endpoint-desc">重置用户密码。</p>

            <h4>请求参数</h4>
            <el-table :data="[{ name: 'newPassword', type: 'string', description: '新密码，6-100 个字符' }]" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </section>

        <!-- ==================== 群组管理 ==================== -->

        <!-- 创建群组 -->
        <section id="group-create" class="doc-section">
          <h2>创建群组</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/groups</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">创建新群组，创建者自动成为群主。</p>

            <h4>请求参数</h4>
            <el-table :data="createGroupParams" border size="small">
              <el-table-column prop="name" label="参数名" width="120" />
              <el-table-column prop="type" label="类型" width="100" />
              <el-table-column prop="required" label="必填" width="60" align="center">
                <template #default="{ row }">
                  <span :class="row.required ? 'text-required' : 'text-optional'">{{ row.required ? '是' : '否' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>请求示例</h4>
            <CodeBlock :code="createGroupRequest" />

            <h4>响应示例</h4>
            <CodeBlock :code="groupResponse" />
          </div>
        </section>

        <!-- 获取群组 -->
        <section id="group-get" class="doc-section">
          <h2>获取群组详情</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/groups/{groupId}</code>
              <span class="auth-badge">需要 scope: group:read</span>
            </div>
            <p class="endpoint-desc">获取指定群组的详细信息。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="groupResponse" />
          </div>
        </section>

        <!-- 更新群组 -->
        <section id="group-update" class="doc-section">
          <h2>更新群组信息</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge put">PUT</span>
              <code class="endpoint-path">/open/api/groups/{groupId}</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">更新群组信息，需要群主或管理员权限。</p>

            <h4>请求参数</h4>
            <el-table :data="updateGroupParams" border size="small">
              <el-table-column prop="name" label="参数名" width="120" />
              <el-table-column prop="type" label="类型" width="100" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </section>

        <!-- 解散群组 -->
        <section id="group-dissolve" class="doc-section">
          <h2>解散群组</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge delete">DELETE</span>
              <code class="endpoint-path">/open/api/groups/{groupId}</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">解散群组，仅群主可操作。解散后群组和所有消息将被删除。</p>
          </div>
        </section>

        <!-- 群成员管理 -->
        <section id="group-members" class="doc-section">
          <h2>群成员管理</h2>

          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/groups/{groupId}/members</code>
              <span class="auth-badge">需要 scope: group:read</span>
            </div>
            <p class="endpoint-desc">获取群成员列表。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="groupMembersResponse" />
          </div>

          <div class="endpoint-card" style="margin-top: 12px;">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/groups/{groupId}/members</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">添加群成员。</p>

            <h4>请求参数</h4>
            <CodeBlock code='{ "memberIds": [123, 456, 789] }' />
          </div>

          <div class="endpoint-card" style="margin-top: 12px;">
            <div class="endpoint-header">
              <span class="method-badge delete">DELETE</span>
              <code class="endpoint-path">/open/api/groups/{groupId}/members/{memberId}</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">移除群成员，需要群主或管理员权限。</p>
          </div>
        </section>

        <!-- 转让群主 -->
        <section id="group-transfer" class="doc-section">
          <h2>转让群主</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/groups/{groupId}/transfer-owner</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">转让群主身份给指定成员，仅群主可操作。</p>

            <h4>请求参数</h4>
            <CodeBlock code='{ "newOwnerId": 123 }' />
          </div>
        </section>

        <!-- 设置管理员 -->
        <section id="group-admin" class="doc-section">
          <h2>设置管理员</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge post">POST</span>
              <code class="endpoint-path">/open/api/groups/{groupId}/members/{memberId}/admin</code>
              <span class="auth-badge">需要 scope: group:write</span>
            </div>
            <p class="endpoint-desc">设置或取消群管理员，仅群主可操作。</p>

            <h4>请求参数</h4>
            <CodeBlock code='{ "admin": true }' />
          </div>
        </section>

        <!-- ==================== 消息管理 ==================== -->

        <!-- 分页查询消息 -->
        <section id="message-query" class="doc-section">
          <h2>分页查询消息</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/messages</code>
              <span class="auth-badge">需要 scope: message:read</span>
            </div>
            <p class="endpoint-desc">分页查询消息，支持多种筛选条件。</p>

            <h4>请求参数</h4>
            <el-table :data="queryMessagesParams" border size="small">
              <el-table-column prop="name" label="参数名" width="140" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="default" label="默认值" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>

            <h4>响应示例</h4>
            <CodeBlock :code="messageListResponse" />
          </div>
        </section>

        <!-- 获取消息详情 -->
        <section id="message-detail" class="doc-section">
          <h2>获取消息详情</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge get">GET</span>
              <code class="endpoint-path">/open/api/messages/{messageId}</code>
              <span class="auth-badge">需要 scope: message:read</span>
            </div>
            <p class="endpoint-desc">获取指定消息的详细信息。</p>

            <h4>响应示例</h4>
            <CodeBlock :code="messageResponse" />
          </div>
        </section>

        <!-- 删除消息 -->
        <section id="message-delete" class="doc-section">
          <h2>删除消息</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge delete">DELETE</span>
              <code class="endpoint-path">/open/api/messages/{messageId}</code>
              <span class="auth-badge">需要 scope: message:write</span>
            </div>
            <p class="endpoint-desc">删除指定消息。</p>

            <h4>请求参数</h4>
            <el-table :data="[{ name: 'reason', type: 'string', default: '-', description: '删除原因（可选）' }]" border size="small">
              <el-table-column prop="name" label="参数名" width="100" />
              <el-table-column prop="type" label="类型" width="80" />
              <el-table-column prop="default" label="默认值" width="80" />
              <el-table-column prop="description" label="说明" />
            </el-table>
          </div>
        </section>

        <!-- 批量删除消息 -->
        <section id="message-batch-delete" class="doc-section">
          <h2>批量删除消息</h2>
          <div class="endpoint-card">
            <div class="endpoint-header">
              <span class="method-badge delete">DELETE</span>
              <code class="endpoint-path">/open/api/messages/batch</code>
              <span class="auth-badge">需要 scope: message:write</span>
            </div>
            <p class="endpoint-desc">批量删除多条消息。</p>

            <h4>请求参数</h4>
            <CodeBlock :code="batchDeleteMessageRequest" />
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, defineComponent, h } from 'vue'

// 代码块组件
const CodeBlock = defineComponent({
  props: {
    code: { type: String, required: true },
    lang: { type: String, default: 'json' }
  },
  setup(props) {
    return () => h('div', { class: 'code-block' }, [
      h('pre', [h('code', props.code)])
    ])
  }
})

const baseUrl = ref(window.location.origin)
const activeSection = ref('overview')
const contentRef = ref<HTMLElement | null>(null)

// 导航项
const navItems = {
  quickStart: [
    { id: 'overview', label: '概述' },
    { id: 'auth', label: '认证方式' },
    { id: 'errors', label: '错误码' },
  ],
  oauth: [
    { id: 'oauth-authorize', label: '获取授权码' },
    { id: 'oauth-token', label: '获取访问令牌' },
    { id: 'oauth-refresh', label: '刷新令牌' },
    { id: 'oauth-revoke', label: '撤销令牌' },
    { id: 'oauth-revoke-user', label: '撤销用户授权' },
  ],
  client: [
    { id: 'client-create', label: '创建客户端' },
    { id: 'client-list', label: '获取列表' },
    { id: 'client-detail', label: '获取详情' },
    { id: 'client-update', label: '更新客户端' },
    { id: 'client-reset', label: '重置密钥' },
    { id: 'client-delete', label: '删除客户端' },
    { id: 'client-quotas', label: '获取配额' },
    { id: 'client-scopes', label: '获取权限' },
  ],
  webhook: [
    { id: 'webhook-create', label: '创建 Webhook' },
    { id: 'webhook-list', label: '获取列表' },
    { id: 'webhook-update', label: '更新 Webhook' },
    { id: 'webhook-delete', label: '删除 Webhook' },
    { id: 'webhook-reset', label: '重置密钥' },
    { id: 'webhook-test', label: '测试 Webhook' },
    { id: 'webhook-events', label: '事件类型' },
    { id: 'webhook-signature', label: '签名验证' },
  ],
  stats: [
    { id: 'stats-overview', label: '统计概览' },
    { id: 'stats-range', label: '时间范围统计' },
    { id: 'stats-logs', label: '调用日志' },
  ],
  user: [
    { id: 'user-create', label: '创建用户' },
    { id: 'user-get', label: '获取用户' },
    { id: 'user-get-by-username', label: '按用户名获取' },
    { id: 'user-search', label: '搜索用户' },
    { id: 'user-update', label: '更新用户' },
    { id: 'user-status', label: '禁用/启用' },
    { id: 'user-reset-password', label: '重置密码' },
  ],
  group: [
    { id: 'group-create', label: '创建群组' },
    { id: 'group-get', label: '获取群组' },
    { id: 'group-update', label: '更新群组' },
    { id: 'group-dissolve', label: '解散群组' },
    { id: 'group-members', label: '成员管理' },
    { id: 'group-transfer', label: '转让群主' },
    { id: 'group-admin', label: '设置管理员' },
  ],
  message: [
    { id: 'message-query', label: '查询消息' },
    { id: 'message-detail', label: '消息详情' },
    { id: 'message-delete', label: '删除消息' },
    { id: 'message-batch-delete', label: '批量删除' },
  ],
}

// 错误码
const errorCodes = [
  { code: '400', message: 'Bad Request', description: '请求参数错误' },
  { code: '401', message: 'Unauthorized', description: '未授权，令牌无效或已过期' },
  { code: '403', message: 'Forbidden', description: '无权限访问该资源' },
  { code: '404', message: 'Not Found', description: '请求的资源不存在' },
  { code: '429', message: 'Too Many Requests', description: '请求频率超过限制' },
  { code: '500', message: 'Internal Server Error', description: '服务器内部错误' },
]

// 授权参数
const authorizeParams = [
  { name: 'responseType', type: 'string', required: true, description: '响应类型，固定值 "code"' },
  { name: 'clientId', type: 'string', required: true, description: '客户端 ID' },
  { name: 'redirectUri', type: 'string', required: true, description: '授权成功后的回调地址，需与注册时一致' },
  { name: 'scope', type: 'string', required: false, description: '请求的权限范围，多个用空格分隔' },
  { name: 'state', type: 'string', required: false, description: '防止 CSRF 的随机字符串，会原样返回' },
]

// Token 参数
const tokenParams = [
  { name: 'grantType', type: 'string', required: true, description: '授权类型：authorization_code / refresh_token / client_credentials' },
  { name: 'clientId', type: 'string', required: true, description: '客户端 ID' },
  { name: 'clientSecret', type: 'string', required: true, description: '客户端密钥' },
  { name: 'code', type: 'string', required: false, description: '授权码（authorization_code 模式必填）' },
  { name: 'redirectUri', type: 'string', required: false, description: '回调地址（authorization_code 模式必填）' },
  { name: 'refreshToken', type: 'string', required: false, description: '刷新令牌（refresh_token 模式必填）' },
  { name: 'scope', type: 'string', required: false, description: '权限范围（client_credentials 模式可选）' },
]

// 创建客户端参数
const createClientParams = [
  { name: 'name', type: 'string', required: true, description: '应用名称，最多 100 字符' },
  { name: 'description', type: 'string', required: false, description: '应用描述，最多 500 字符' },
  { name: 'logo', type: 'string', required: false, description: '应用 Logo URL' },
  { name: 'homepageUrl', type: 'string', required: false, description: '应用主页 URL' },
  { name: 'callbackUrls', type: 'string[]', required: false, description: '授权回调地址列表' },
  { name: 'scopes', type: 'string[]', required: false, description: '申请的权限范围' },
]

// Webhook 参数
const webhookParams = [
  { name: 'url', type: 'string', required: true, default: '-', description: 'Webhook 回调地址，需支持 POST 请求' },
  { name: 'events', type: 'string[]', required: false, default: '[]', description: '订阅的事件类型列表' },
  { name: 'enabled', type: 'boolean', required: false, default: 'true', description: '是否启用' },
  { name: 'retryCount', type: 'number', required: false, default: '3', description: '调用失败时的重试次数' },
  { name: 'timeout', type: 'number', required: false, default: '10', description: '请求超时时间（秒）' },
]

// Webhook 事件
const webhookEvents = [
  { event: 'message.created', description: '新消息发送时触发' },
  { event: 'message.updated', description: '消息更新时触发（如编辑）' },
  { event: 'message.deleted', description: '消息删除时触发' },
  { event: 'group.created', description: '群组创建时触发' },
  { event: 'group.updated', description: '群组信息更新时触发' },
  { event: 'group.member.added', description: '成员加入群组时触发' },
  { event: 'group.member.removed', description: '成员离开或被移除群组时触发' },
  { event: 'user.status.changed', description: '用户在线状态变更时触发' },
]

// 统计参数
const statsParams = [
  { name: 'period', type: 'string', required: false, default: 'TODAY', description: '统计周期：TODAY / WEEK / MONTH' },
]

const statsRangeParams = [
  { name: 'startTime', type: 'datetime', required: true, description: '开始时间，ISO 8601 格式' },
  { name: 'endTime', type: 'datetime', required: true, description: '结束时间，ISO 8601 格式' },
]

const logsParams = [
  { name: 'page', type: 'number', default: '1', description: '页码' },
  { name: 'size', type: 'number', default: '20', description: '每页数量' },
]

// 代码示例
const responseFormat = `{
  "code": 200,
  "message": "success",
  "data": { ... }
}`

const errorResponseFormat = `{
  "code": 401,
  "message": "Invalid access token",
  "data": null
}`

const successResponse = `{
  "code": 200,
  "message": "success",
  "data": null
}`

const authorizeRequestExample = `{
  "responseType": "code",
  "clientId": "app_xxxxxxxxxxxx",
  "redirectUri": "https://your-app.com/callback",
  "scope": "read write",
  "state": "random_state_string"
}`

const authorizeResponseExample = `{
  "code": 200,
  "message": "success",
  "data": "https://your-app.com/callback?code=abc123def456&state=random_state_string"
}`

const tokenAuthCodeRequest = `{
  "grantType": "authorization_code",
  "clientId": "app_xxxxxxxxxxxx",
  "clientSecret": "secret_xxxxxxxxxxxx",
  "code": "abc123def456",
  "redirectUri": "https://your-app.com/callback"
}`

const tokenClientCredRequest = `{
  "grantType": "client_credentials",
  "clientId": "app_xxxxxxxxxxxx",
  "clientSecret": "secret_xxxxxxxxxxxx",
  "scope": "read write"
}`

const refreshTokenRequest = `{
  "grantType": "refresh_token",
  "clientId": "app_xxxxxxxxxxxx",
  "clientSecret": "secret_xxxxxxxxxxxx",
  "refreshToken": "your_refresh_token"
}`

const tokenResponseExample = `{
  "access_token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiIxIiwidXNl...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "refresh_token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiIxIiwidHlw...",
  "scope": "read write"
}`

const createClientRequest = `{
  "name": "我的应用",
  "description": "应用描述信息",
  "logo": "https://example.com/logo.png",
  "homepageUrl": "https://example.com",
  "callbackUrls": [
    "https://example.com/callback",
    "https://example.com/oauth/callback"
  ],
  "scopes": ["read", "write", "message"]
}`

const createClientResponse = `{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "clientId": "app_xxxxxxxxxxxx",
    "clientSecret": "secret_xxxxxxxxxxxx",
    "name": "我的应用",
    "description": "应用描述信息",
    "logo": "https://example.com/logo.png",
    "homepageUrl": "https://example.com",
    "callbackUrls": [
      "https://example.com/callback"
    ],
    "scopes": ["read", "write", "message"],
    "status": "ACTIVE",
    "createdAt": "2024-01-01T00:00:00"
  }
}`

const clientListResponse = `{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "clientId": "app_xxxxxxxxxxxx",
      "name": "我的应用",
      "status": "ACTIVE",
      "createdAt": "2024-01-01T00:00:00"
    }
  ]
}`

const scopesResponse = `{
  "code": 200,
  "message": "success",
  "data": ["read", "write", "message"]
}`

const webhookCreateRequest = `{
  "url": "https://your-server.com/webhook",
  "events": [
    "message.created",
    "message.deleted",
    "group.member.added"
  ],
  "enabled": true,
  "retryCount": 3,
  "timeout": 10
}`

const webhookCreateResponse = `{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "clientId": "app_xxxxxxxxxxxx",
    "url": "https://your-server.com/webhook",
    "secret": "whsec_xxxxxxxxxxxx",
    "events": ["message.created", "message.deleted", "group.member.added"],
    "enabled": true,
    "retryCount": 3,
    "timeout": 10,
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2024-01-01T00:00:00"
  }
}`

const webhookTestResponse = `{
  "code": 200,
  "message": "success",
  "data": true
}`

const webhookPayloadExample = `{
  "event": "message.created",
  "timestamp": "2024-01-01T12:00:00",
  "data": {
    "id": "1234567890123456789",
    "conversationId": "9876543210987654321",
    "senderId": 123,
    "senderName": "张三",
    "type": "TEXT",
    "content": "你好",
    "sendTime": "2024-01-01T12:00:00"
  }
}`

const webhookSignatureHeaders = `X-Webhook-Signature: sha256=a1b2c3d4e5f6...
X-Webhook-Timestamp: 1704067200`

const signatureJavaCode = `import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.HexFormat;

public boolean verifySignature(String payload, String timestamp,
                                String signature, String secret) {
    try {
        String signedPayload = timestamp + "." + payload;
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
        byte[] hash = mac.doFinal(signedPayload.getBytes());
        String expectedSignature = "sha256=" + HexFormat.of().formatHex(hash);
        return expectedSignature.equals(signature);
    } catch (Exception e) {
        return false;
    }
}`

const signatureNodeCode = `const crypto = require('crypto');

function verifySignature(payload, timestamp, signature, secret) {
    const signedPayload = \`\${timestamp}.\${payload}\`;
    const expectedSignature = 'sha256=' +
        crypto.createHmac('sha256', secret)
              .update(signedPayload)
              .digest('hex');
    return expectedSignature === signature;
}`

const signaturePythonCode = `import hmac
import hashlib

def verify_signature(payload, timestamp, signature, secret):
    signed_payload = f"{timestamp}.{payload}"
    expected_signature = "sha256=" + hmac.new(
        secret.encode(),
        signed_payload.encode(),
        hashlib.sha256
    ).hexdigest()
    return expected_signature == signature`

const statsResponse = `{
  "code": 200,
  "message": "success",
  "data": {
    "clientId": "app_xxxxxxxxxxxx",
    "period": "TODAY",
    "totalCalls": 10000,
    "successCalls": 9800,
    "failedCalls": 200,
    "avgResponseTime": 45.5,
    "errorRate": 2.0,
    "callsByPath": {
      "/api/messages": 5000,
      "/api/users": 3000,
      "/api/groups": 2000
    },
    "callsByResponseCode": {
      "200": 9800,
      "400": 100,
      "500": 100
    },
    "startTime": "2024-01-01T00:00:00",
    "endTime": "2024-01-01T23:59:59"
  }
}`

const logsResponse = `{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "clientId": "app_xxxxxxxxxxxx",
      "userId": 123,
      "apiPath": "/api/messages",
      "method": "POST",
      "requestParams": "{\\"conversationId\\":1}",
      "responseCode": 200,
      "responseTime": 45,
      "ipAddress": "192.168.1.1",
      "userAgent": "Mozilla/5.0...",
      "createdAt": "2024-01-01T12:00:00"
    }
  ]
}`

// ==================== 用户管理 ====================

const createUserParams = [
  { name: 'username', type: 'string', required: true, description: '用户名，3-50 个字符' },
  { name: 'password', type: 'string', required: true, description: '密码，6-100 个字符' },
  { name: 'nickname', type: 'string', required: true, description: '昵称，最多 50 个字符' },
  { name: 'email', type: 'string', required: false, description: '邮箱' },
  { name: 'phone', type: 'string', required: false, description: '手机号' },
  { name: 'avatar', type: 'string', required: false, description: '头像 URL' },
]

const searchUserParams = [
  { name: 'keyword', type: 'string', default: '-', description: '搜索关键字（用户名或昵称）' },
  { name: 'page', type: 'number', default: '1', description: '页码' },
  { name: 'size', type: 'number', default: '20', description: '每页数量' },
]

const updateUserParams = [
  { name: 'nickname', type: 'string', description: '昵称' },
  { name: 'avatar', type: 'string', description: '头像 URL' },
  { name: 'email', type: 'string', description: '邮箱' },
  { name: 'phone', type: 'string', description: '手机号' },
]

const createUserRequest = `{
  "username": "newuser",
  "password": "123456",
  "nickname": "新用户",
  "email": "user@example.com",
  "phone": "13800138000",
  "avatar": "https://example.com/avatar.png"
}`

const userResponse = `{
  "code": 200,
  "message": "success",
  "data": {
    "id": 123,
    "username": "newuser",
    "nickname": "新用户",
    "avatar": "https://example.com/avatar.png",
    "email": "user@example.com",
    "phone": "13800138000",
    "status": "ACTIVE",
    "online": false,
    "lastLoginTime": "2024-01-01T12:00:00",
    "createdAt": "2024-01-01T00:00:00"
  }
}`

// ==================== 群组管理 ====================

const createGroupParams = [
  { name: 'name', type: 'string', required: true, description: '群名称，最多 50 个字符' },
  { name: 'avatar', type: 'string', required: false, description: '群头像 URL' },
  { name: 'description', type: 'string', required: false, description: '群描述，最多 500 个字符' },
  { name: 'memberIds', type: 'number[]', required: false, description: '初始成员 ID 列表' },
  { name: 'maxMembers', type: 'number', required: false, description: '最大成员数，默认 500' },
]

const updateGroupParams = [
  { name: 'name', type: 'string', description: '群名称' },
  { name: 'avatar', type: 'string', description: '群头像 URL' },
  { name: 'description', type: 'string', description: '群描述' },
]

const createGroupRequest = `{
  "name": "技术交流群",
  "avatar": "https://example.com/group.png",
  "description": "技术分享与交流",
  "memberIds": [101, 102, 103],
  "maxMembers": 200
}`

const groupResponse = `{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "name": "技术交流群",
    "avatar": "https://example.com/group.png",
    "description": "技术分享与交流",
    "ownerId": 100,
    "ownerName": "张三",
    "type": "NORMAL",
    "maxMembers": 200,
    "memberCount": 4,
    "conversationId": 1001,
    "createdAt": "2024-01-01T00:00:00"
  }
}`

const groupMembersResponse = `{
  "code": 200,
  "message": "success",
  "data": [
    {
      "userId": 100,
      "username": "zhangsan",
      "nickname": "张三",
      "avatar": "https://example.com/avatar1.png",
      "role": "OWNER",
      "groupNickname": null,
      "joinedAt": "2024-01-01T00:00:00"
    },
    {
      "userId": 101,
      "username": "lisi",
      "nickname": "李四",
      "avatar": "https://example.com/avatar2.png",
      "role": "ADMIN",
      "groupNickname": "管理员李四",
      "joinedAt": "2024-01-01T00:01:00"
    }
  ]
}`

// ==================== 消息管理 ====================

const queryMessagesParams = [
  { name: 'conversationId', type: 'number', default: '-', description: '会话 ID（可选筛选）' },
  { name: 'senderId', type: 'number', default: '-', description: '发送者 ID（可选筛选）' },
  { name: 'type', type: 'string', default: '-', description: '消息类型（可选筛选）' },
  { name: 'keyword', type: 'string', default: '-', description: '搜索关键字（可选筛选）' },
  { name: 'page', type: 'number', default: '1', description: '页码' },
  { name: 'size', type: 'number', default: '20', description: '每页数量' },
]

const messageListResponse = `{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": "1234567890123456789",
      "conversationId": 1001,
      "senderId": 100,
      "senderName": "张三",
      "senderAvatar": "https://example.com/avatar.png",
      "type": "TEXT",
      "content": "你好，这是一条测试消息",
      "replyToId": null,
      "status": "SENT",
      "sendTime": "2024-01-01T12:00:00"
    }
  ]
}`

const messageResponse = `{
  "code": 200,
  "message": "success",
  "data": {
    "id": "1234567890123456789",
    "conversationId": 1001,
    "senderId": 100,
    "senderName": "张三",
    "senderAvatar": "https://example.com/avatar.png",
    "type": "TEXT",
    "content": "你好，这是一条测试消息",
    "replyToId": null,
    "status": "SENT",
    "sendTime": "2024-01-01T12:00:00"
  }
}`

const batchDeleteMessageRequest = `{
  "messageIds": [1234567890123456789, 1234567890123456790],
  "reason": "违规内容"
}`

const scrollToSection = (sectionId: string) => {
  activeSection.value = sectionId
  const element = document.getElementById(sectionId)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

const handleScroll = () => {
  if (!contentRef.value) return
  const sections = contentRef.value.querySelectorAll('.doc-section')
  const scrollTop = contentRef.value.scrollTop

  for (let i = sections.length - 1; i >= 0; i--) {
    const section = sections[i] as HTMLElement
    if (section.offsetTop <= scrollTop + 100) {
      activeSection.value = section.id
      break
    }
  }
}

onMounted(() => {
  if (contentRef.value) {
    contentRef.value.addEventListener('scroll', handleScroll)
  }
})

onUnmounted(() => {
  if (contentRef.value) {
    contentRef.value.removeEventListener('scroll', handleScroll)
  }
})
</script>

<style scoped>
.api-docs-page {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-description {
  color: #6b7280;
  font-size: 14px;
  margin-top: 4px;
}

.docs-layout {
  flex: 1;
  display: flex;
  gap: 24px;
  min-height: 0;
}

.docs-sidebar {
  width: 200px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  height: fit-content;
  position: sticky;
  top: 0;
  max-height: calc(100vh - 160px);
  overflow-y: auto;
}

.sidebar-section {
  margin-bottom: 16px;
}

.sidebar-title {
  font-size: 11px;
  font-weight: 600;
  color: #9ca3af;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 6px;
  padding-left: 8px;
}

.sidebar-item {
  padding: 6px 10px;
  font-size: 13px;
  color: #4b5563;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.sidebar-item:hover {
  background: #f3f4f6;
  color: #1f2937;
}

.sidebar-item.active {
  background: #eff6ff;
  color: #2563eb;
  font-weight: 500;
}

.docs-content {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 32px;
  overflow-y: auto;
  max-height: calc(100vh - 160px);
}

.doc-section {
  padding-bottom: 32px;
  margin-bottom: 32px;
  border-bottom: 1px solid #e5e7eb;
}

.doc-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.doc-section h2 {
  font-size: 22px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px 0;
}

.doc-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  margin: 20px 0 10px 0;
}

.doc-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #4b5563;
  margin: 16px 0 8px 0;
}

.doc-section p {
  color: #4b5563;
  line-height: 1.6;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.doc-section ul,
.doc-section ol {
  color: #4b5563;
  line-height: 1.7;
  padding-left: 20px;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.doc-section code {
  background: #f3f4f6;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
  color: #e11d48;
}

/* 确保代码块内的 code 不受上面样式影响 */
.doc-section :deep(.code-block code) {
  background: none;
  color: #d4d4d4;
  padding: 0;
}

.note {
  color: #6b7280 !important;
  font-size: 13px !important;
  font-style: italic;
}

.info-box {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  padding: 16px;
  margin: 16px 0;
}

.info-title {
  font-weight: 600;
  color: #1e40af;
  margin-bottom: 8px;
  font-size: 13px;
}

.base-url {
  display: block;
  background: #1e40af;
  color: #fff !important;
  padding: 10px 16px;
  border-radius: 4px;
  font-size: 14px;
}

:deep(.code-block) {
  background: #1e1e1e;
  border-radius: 6px;
  margin: 10px 0;
  overflow: hidden;
}

:deep(.code-block pre) {
  margin: 0;
  padding: 14px;
  overflow-x: auto;
}

:deep(.code-block code) {
  background: none !important;
  color: #d4d4d4 !important;
  padding: 0 !important;
  font-size: 13px;
  line-height: 1.5;
  white-space: pre;
}

.auth-modes {
  display: grid;
  gap: 12px;
  margin: 12px 0;
}

.auth-mode {
  background: #f9fafb;
  border-radius: 8px;
  padding: 14px;
}

.auth-mode h4 {
  margin: 0 0 8px 0 !important;
  color: #1f2937;
  font-size: 14px;
}

.auth-mode p {
  margin-bottom: 8px !important;
  font-size: 13px;
}

.auth-mode ol {
  margin-bottom: 0 !important;
  font-size: 13px;
}

/* Endpoint Card */
.endpoint-card {
  background: #f9fafb;
  border-radius: 8px;
  padding: 16px;
  margin: 12px 0;
}

.endpoint-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.method-badge {
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
}

.method-badge.get { background: #dcfce7; color: #166534; }
.method-badge.post { background: #dbeafe; color: #1e40af; }
.method-badge.put { background: #fef3c7; color: #92400e; }
.method-badge.delete { background: #fee2e2; color: #991b1b; }

.endpoint-path {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937 !important;
  background: #fff !important;
  padding: 6px 12px !important;
  border-radius: 4px;
  border: 1px solid #e5e7eb;
}

.auth-badge {
  background: #fef3c7;
  color: #92400e;
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 4px;
}

.endpoint-desc {
  color: #6b7280 !important;
  margin-bottom: 12px !important;
  font-size: 13px !important;
}

.endpoint-card h4 {
  margin: 14px 0 6px 0 !important;
  font-size: 13px;
  color: #6b7280;
}

/* 表格样式 */
:deep(.el-table) {
  font-size: 13px;
}

:deep(.el-table th) {
  background: #f9fafb !important;
  font-weight: 600;
}

.text-required { color: #dc2626; font-weight: 500; }
.text-optional { color: #9ca3af; }

/* 滚动条 */
.docs-sidebar::-webkit-scrollbar,
.docs-content::-webkit-scrollbar {
  width: 6px;
}

.docs-sidebar::-webkit-scrollbar-thumb,
.docs-content::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}
</style>
