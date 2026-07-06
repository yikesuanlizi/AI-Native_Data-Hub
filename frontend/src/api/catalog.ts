import request from '@/utils/request'

/* ===================== 数据资产 ===================== */

/** 数据资产分页查询 */
export function pageCatalogAssets(params: any) {
  return request.get('/api/catalog/asset/page', { params })
}

/** 数据资产详情 */
export function getCatalogAssetDetail(id: number) {
  return request.get(`/api/catalog/asset/${id}`)
}

/** 新增数据资产 */
export function createCatalogAsset(data: any) {
  return request.post('/api/catalog/asset', data)
}

/** 更新数据资产 */
export function updateCatalogAsset(data: any) {
  return request.put('/api/catalog/asset', data)
}

/** 删除数据资产 */
export function deleteCatalogAsset(id: number) {
  return request.delete(`/api/catalog/asset/${id}`)
}

/** 按分类查询数据资产列表 */
export function listCatalogAssetsByCategory(categoryId: number) {
  return request.get(`/api/catalog/asset/category/${categoryId}`)
}

/** 按标签查询数据资产列表 */
export function listCatalogAssetsByTag(tagId: number) {
  return request.get(`/api/catalog/asset/tag/${tagId}`)
}

/** 发布数据资产（更新状态） */
export function publishCatalogAsset(id: number, status: number) {
  return request.put(`/api/catalog/asset/publish/${id}`, null, { params: { status } })
}

/* ===================== 资产-标签关联 ===================== */

/** 按资产查询标签关联列表 */
export function listCatalogAssetTagsByAsset(assetId: number) {
  return request.get(`/api/catalog/asset-tag/asset/${assetId}`)
}

/** 按标签查询资产-标签关联列表 */
export function listCatalogAssetTagsByTag(tagId: number) {
  return request.get(`/api/catalog/asset-tag/tag/${tagId}`)
}

/** 批量绑定资产标签 */
export function bindAssetTags(data: { assetId: number; tagIds: number[] }) {
  return request.post('/api/catalog/asset-tag/bind', data)
}

/* ===================== 资产分类 ===================== */

/** 分类分页查询 */
export function getCatalogCategoryPage(params: any) {
  return request.get('/api/catalog/category/page', { params })
}

/** 分类树 */
export function listCatalogCategories() {
  return request.get('/api/catalog/category/tree')
}

/** 查询子分类列表 */
export function listCatalogCategoryChildren(parentId: number) {
  return request.get(`/api/catalog/category/children/${parentId}`)
}

/** 分类详情 */
export function getCatalogCategoryDetail(id: number) {
  return request.get(`/api/catalog/category/${id}`)
}

/** 新增分类 */
export function createCatalogCategory(data: any) {
  return request.post('/api/catalog/category', data)
}

/** 更新分类 */
export function updateCatalogCategory(data: any) {
  return request.put('/api/catalog/category', data)
}

/** 删除分类 */
export function deleteCatalogCategory(id: number) {
  return request.delete(`/api/catalog/category/${id}`)
}

/* ===================== 标签字典 ===================== */

/** 标签字典分页查询 */
export function pageCatalogTags(params: any) {
  return request.get('/api/catalog/tag/page', { params })
}

/** 标签详情 */
export function getCatalogTagDetail(id: number) {
  return request.get(`/api/catalog/tag/${id}`)
}

/** 新增标签 */
export function createCatalogTag(data: any) {
  return request.post('/api/catalog/tag', data)
}

/** 更新标签 */
export function updateCatalogTag(data: any) {
  return request.put('/api/catalog/tag', data)
}

/** 删除标签 */
export function deleteCatalogTag(id: number) {
  return request.delete(`/api/catalog/tag/${id}`)
}
