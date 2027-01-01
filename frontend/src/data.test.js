import { test } from 'node:test';
import assert from 'node:assert/strict';
import { buildStations, layoutStations, normalizeStreet, signName } from './data.js';

const street = () => ({
  main: { title: '关于我', subtitle: 'ABOUT ME', summary: 'Java 工程师', url: '/about' },
  categories: [
    {
      title: '编程分享', subtitle: '86 篇', summary: '编程技术', url: '/categories/coding-share',
      posts: [
        { title: '文章 A', url: '/post/a', date: '2026-10' },
        { title: '', url: '', date: '' },
      ],
    },
    { title: '个人常用', subtitle: '69 篇', summary: '', url: '/categories/personal', posts: [] },
  ],
  posts: [],
  totalPosts: 202,
});

test('normalizeStreet 校验并归一化街道数据', () => {
  const normalized = normalizeStreet(street());
  assert.equal(normalized.main.title, '关于我');
  assert.equal(normalized.categories.length, 2);
  // 空标题/空链接的分类文章被过滤
  assert.equal(normalized.categories[0].posts.length, 1);
  assert.equal(normalized.totalPosts, 202);
  assert.throws(() => normalizeStreet(null));
  assert.throws(() => normalizeStreet([]));
});

test('buildStations 生成分类房子（造型轮换，无主建筑）', () => {
  const streetData = normalizeStreet(street());
  const stations = buildStations(streetData);
  assert.equal(stations.length, 2);

  const category = stations[0];
  assert.equal(category.id, 'category-0');
  assert.equal(category.kind, 'category');
  assert.equal(category.number, '01');
  assert.equal(category.posts.length, 1);
  assert.equal(category.type, 'archive');

  assert.equal(stations[1].id, 'category-1');
  assert.equal(stations[1].number, '02');
  assert.equal(stations[1].type, 'workshop');
});

test('layoutStations 排布两排建筑并保留字段', () => {
  const layout = layoutStations(buildStations(normalizeStreet(street())));
  assert.equal(layout.buildings.length, 2);
  assert.equal(layout.buildings[0].z, -4.7);
  assert.equal(layout.buildings[1].z, 4.7);
  assert.equal(layout.buildings[1].facing, Math.PI);
  assert.ok(layout.width > 0);
});

test('signName 按视觉宽度截断长标题', () => {
  assert.equal(signName('关于我'), '关于我');
  assert.equal(signName('短视频提效工具·剪切流完整版说明书'), '短视频提效工具…');
  assert.equal(signName('DGX Spark 4 Review'), 'DGX Spark 4 Re…');
  assert.equal(signName('短'), '短');
});

test('normalizeStreet 只放行安全链接（站内路径/锚点/http(s)），危险协议丢弃为无链接', () => {
  const mainUrl = url => normalizeStreet({
    main: { title: '关于我', subtitle: '', summary: '', url },
    categories: [],
    totalPosts: 0,
  }).main.url;
  assert.equal(mainUrl('/posts/x'), '/posts/x');
  assert.equal(mainUrl('#top'), '#top');
  assert.equal(mainUrl('https://ok'), 'https://ok');
  assert.equal(mainUrl('HTTP://ok'), 'HTTP://ok');
  // javascript:/data:/vbscript: 及带前导空格的变体全部丢弃
  assert.equal(mainUrl('javascript:alert(1)'), '');
  assert.equal(mainUrl('JavaScript:alert(1)'), '');
  assert.equal(mainUrl('data:text/html,<b>x</b>'), '');
  assert.equal(mainUrl('vbscript:msgbox'), '');
  assert.equal(mainUrl(' javascript:alert(1)'), '');
});

test('normalizeStreet 过滤分类文章里的危险链接', () => {
  const streetData = normalizeStreet({
    main: { title: '关于我', subtitle: '', summary: '', url: '/about' },
    categories: [
      {
        title: '编程分享', subtitle: '', summary: '', url: '/categories/coding-share',
        posts: [
          { title: '好文章', url: '/post/ok', date: '2026-12' },
          { title: '坏文章', url: 'javascript:alert(1)', date: '' },
        ],
      },
    ],
    totalPosts: 1,
  });
  assert.equal(streetData.categories[0].posts.length, 1);
  assert.equal(streetData.categories[0].posts[0].url, '/post/ok');
});
