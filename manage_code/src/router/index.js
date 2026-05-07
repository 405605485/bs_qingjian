import { createRouter, createWebHashHistory } from 'vue-router'
import address from '@/views/address/list'
import yonghu from '@/views/yonghu/list'
import discussshangpinxinxi from '@/views/discussshangpinxinxi/list'
import shangpinxinxi from '@/views/shangpinxinxi/list'
import orders from '@/views/orders/list'
import storeup from '@/views/storeup/list'
import shangpinleixing from '@/views/shangpinleixing/list'
import config from '@/views/config/list'
import users from '@/views/users/list'
import cart from '@/views/cart/list'
import shangjia from '@/views/shangjia/list'
import yonghuCenter from '@/views/yonghu/center'
import messageList from '@/views/message/list'
import userReportList from '@/views/userReport/list'

export const routes = [
	{
		path: '/login',
		name: 'login',
		component: () => import('../views/login.vue')
	},
	{
		path: '/register',
		name: 'register',
		component: () => import('../views/yonghu/register.vue')
	},
	{
		path: '/',
		name: 'root',
		component: () => import('../views/index'),
		children: [
			{
				path: '/',
				name: 'home',
				component: () => import('../views/HomeView.vue'),
				meta: {
					affix: true
				}
			},
			{
				path: '/updatepassword',
				name: 'updatepassword',
				component: () => import('../views/updatepassword.vue')
			},
			{
				path: '/yonghuCenter',
				name: 'yonghuCenter',
				component: yonghuCenter
			},
			{
				path: '/address',
				name: 'address',
				component: address
			},
			{
				path: '/yonghu',
				name: 'yonghu',
				component: yonghu
			},
			{
				path: '/shangjia',
				name: 'shangjia',
				component: shangjia
			},
			{
				path: '/discussshangpinxinxi',
				name: 'discussshangpinxinxi',
				component: discussshangpinxinxi
			},
			{
				path: '/shangpinxinxi',
				name: 'shangpinxinxi',
				component: shangpinxinxi
			},
			{
				path: '/orders',
				name: 'orders',
				component: orders
			},
			{
				path: '/storeup',
				name: 'storeup',
				component: storeup
			},
			{
				path: '/shangpinleixing',
				name: 'shangpinleixing',
				component: shangpinleixing
			},
			{
				path: '/config',
				name: 'config',
				component: config
			},
			{
				path: '/users',
				name: 'users',
				component: users
			},
			{
				path: '/message',
				name: 'message',
				component: messageList
			},
			{
				path: '/userReport',
				name: 'userReport',
				component: userReportList
			},
			{
				path: '/cart',
				name: 'cart',
				component: cart
			}
		]
	}
]

const router = createRouter({
	history: createWebHashHistory(process.env.BASE_URL),
	routes
})

export default router
