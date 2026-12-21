<template>
  <div>
    <div class="page-head">
      <div>
        <h1>项目说明</h1>
        <p>校园失物招领平台 · JavaEE 企业级开发期末项目</p>
      </div>
    </div>

    <div class="dash-grid">
      <div class="card">
        <div class="card-head"><h2><el-icon><InfoFilled /></el-icon>系统简介</h2></div>
        <div class="card-body">
          <div class="desc-block" style="margin-bottom: 14px">
            校园失物招领平台面向高校师生，提供寻物启事、失物招领信息的发布、检索、认领验证与归还管理，
            并通过智能配对、热力统计与校园地图帮助失物尽快回到主人手中。
          </div>
          <div class="section-title">功能一览</div>
          <ul style="margin: 0; padding-left: 20px; line-height: 2">
            <li>用户注册、账号密码登录、安全问题找回密码</li>
            <li>失物招领信息 CRUD、组合查询与后端分页</li>
            <li>认领验证、状态流转与事件时间线</li>
            <li>智能配对：分类 28 + 特征 40 + 地点 22 + 时间 10</li>
            <li>失物热力图、ECharts 统计看板、校园地图</li>
            <li>管理员后台：用户管理、信息管理、分类管理</li>
          </ul>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h2><el-icon><Setting /></el-icon>技术架构</h2></div>
        <div class="card-body">
          <div class="info-grid" style="margin-top: 0">
            <div class="info-cell"><div class="k">后端</div><div class="v">Spring Boot 4.1.1</div></div>
            <div class="info-cell"><div class="k">Java</div><div class="v">JDK 21</div></div>
            <div class="info-cell"><div class="k">数据库</div><div class="v">MySQL 8</div></div>
            <div class="info-cell"><div class="k">构建</div><div class="v">Maven 3.9</div></div>
            <div class="info-cell"><div class="k">前端</div><div class="v">Vue 3 + Vite</div></div>
            <div class="info-cell"><div class="k">组件 / 请求</div><div class="v">Element Plus / Axios</div></div>
            <div class="info-cell"><div class="k">可视化</div><div class="v">ECharts / Leaflet</div></div>
            <div class="info-cell"><div class="k">认证</div><div class="v">JWT + Spring Security</div></div>
          </div>
          <div class="section-title">架构说明</div>
          <div class="desc-block">
            前后端完全分离：frontend/ 为 Vue 3 SPA，所有数据通过 /api/** RESTful JSON 接口获取；
            backend/ 按 controller、service、repository、entity、dto、config、security 分层，
            使用无状态 JWT 认证，按 USER / ADMIN 角色控制接口权限。
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
