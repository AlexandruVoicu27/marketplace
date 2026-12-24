import { Route, Routes } from 'react-router-dom'
import Area from './components/Area.jsx'
import Header from './components/Header.jsx'
import RequireLogin from './components/RequireLogin.jsx'
import CartPage from './pages/CartPage.jsx'
import CatalogPage from './pages/CatalogPage.jsx'
import CheckEmailPage from './pages/CheckEmailPage.jsx'
import CheckoutPage from './pages/CheckoutPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import OrdersPage from './pages/OrdersPage.jsx'
import ProductPage from './pages/ProductPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import VerifyEmailPage from './pages/VerifyEmailPage.jsx'
import AdminCategoriesPage from './pages/admin/AdminCategoriesPage.jsx'
import AdminDashboardPage from './pages/admin/AdminDashboardPage.jsx'
import AdminOrdersPage from './pages/admin/AdminOrdersPage.jsx'
import AdminUsersPage from './pages/admin/AdminUsersPage.jsx'
import { EditProductPage, NewProductPage } from './pages/seller/ProductFormPage.jsx'
import ProductStatsPage from './pages/seller/ProductStatsPage.jsx'
import SellerDashboardPage from './pages/seller/SellerDashboardPage.jsx'
import SellerProductsPage from './pages/seller/SellerProductsPage.jsx'

const SELLER_LINKS = [
  { to: '/seller', label: 'Dashboard', end: true },   // end: active only on exactly this address
  { to: '/seller/products', label: 'My products', end: true },
  { to: '/seller/products/new', label: 'Add a product' },
]

const ADMIN_LINKS = [
  { to: '/admin', label: 'Dashboard', end: true },
  { to: '/admin/orders', label: 'Orders' },
  { to: '/admin/users', label: 'Users' },
  { to: '/admin/categories', label: 'Categories' },
]

// Which page is shown for which address
export default function App() {
  return (
    <>
      <Header />
      <Routes>
        <Route path="/" element={<CatalogPage />} />
        <Route path="/products/:id" element={<ProductPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/check-email" element={<CheckEmailPage />} />
        <Route path="/verify-email" element={<VerifyEmailPage />} />
        <Route path="/cart" element={<RequireLogin><CartPage /></RequireLogin>} />
        <Route path="/checkout" element={<RequireLogin><CheckoutPage /></RequireLogin>} />
        <Route path="/orders" element={<RequireLogin><OrdersPage /></RequireLogin>} />
        <Route path="/seller" element={<Area role="SELLER" title="My shop" links={SELLER_LINKS} />}>
          <Route index element={<SellerDashboardPage />} />
          <Route path="products" element={<SellerProductsPage />} />
          <Route path="products/new" element={<NewProductPage />} />
          <Route path="products/:id" element={<ProductStatsPage />} />
          <Route path="products/:id/edit" element={<EditProductPage />} />
        </Route>
        <Route path="/admin" element={<Area role="ADMIN" title="Admin" links={ADMIN_LINKS} />}>
          <Route index element={<AdminDashboardPage />} />
          <Route path="orders" element={<AdminOrdersPage />} />
          <Route path="users" element={<AdminUsersPage />} />
          <Route path="categories" element={<AdminCategoriesPage />} />
        </Route>
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </>
  )
}
