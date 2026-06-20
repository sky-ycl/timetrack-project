import type { Post } from './types'

const AVATAR_1 = 'https://lh3.googleusercontent.com/aida-public/AB6AXuB10ZfoVCs9FPvhbKdSx_9vMKwd4u1WF_OWCtB5fcklK64TTFYirVZsvU-zkvh90et3OCAynq5QXBMdCfCOhwry4x3lCt8ki2TjKbKuLvvm49XFMlR_RtANgsrTSHL3O6GPyG4MRLBMR6mtjo5JlIkxcjlnjfM9SVmQPyGHxdoaCZnVXm5ZRZLPaJOO4Qe-jRQZohIvVBu3-WvKd8NnEifMUMSMrQxQxKxzAtiBsIT12Y2UUEQg3N5l-DtDfjTe1CBPEMG-8dEEXjVY'
const AVATAR_2 = 'https://lh3.googleusercontent.com/aida-public/AB6AXuB0EYu5J3FheF7iiqfdPBzhHHmYzd-YHCqiuS2CXsurLNfHk-vrL1H4wjgKxg4RQ-0xQpZEOcbllgod4w2-hQiWTxaioGZoXFMEBMAH_qyOU-tBSFMfjOAhRhxx9PhpEHQQdrDUbeZ4HDp5L62k3NVJoI4umNYWmSIeAhS8Z1eV2JQtehjEuoI9YZxFLnSU9zXE1lDwLrULy17sp7Zz7hNUqo4HTrlD-xUcMZYYsz52jyQa9blFQuZ-OCRulonGV3xHjEh8Be2e4mHD'
const IMG_1 = 'https://lh3.googleusercontent.com/aida-public/AB6AXuCGSsQv88Z1JD-KTYPIIl7tmzLsElTQQVQoNpo2xuqKQjKxYK1jOeclPsL4pMURgN8qVCIuKNMYKFHpBducEGVIiof55504SyVENedJLmvdcOKq8q1bNTq8GSM5koxCFYqp1FlzrB2cG0rf7RDXTe6OD2q_RoDk66F9GFUFuX7Y9Kqw-EDgFksL3tn4TBkJGqkRr6YxNXYzTZMsnCNgrOp0aSuGIXB5qqhqRGvBFcYAB27dYk_XMeYKqPX8R7XiCLfzbp7ssldSp3Re'
const IMG_2 = 'https://lh3.googleusercontent.com/aida-public/AB6AXuAjpqFg59qzIVj7BRS6sPBZcE9MTg1JmGhSro4c9LD4psgdCfKsC0g88pKf2nNxbMQAdXVd1AxqzBFAeNGVGssirFZNC8OkrAE2uD5rAlqhGE5hGCnPPiBl0oYCXffQRsHc6eEUOTqRlQGRmvfSn6mXA3wZo1ivwCIFTQys_y7xBu184o8tVihaISIAYYiqPlo-VnhkJbTXQhezPUNiGl84qIVhle78GG17h1-AyNgoMW5E1UBCo-Adkn0Z_FUfn4n1rvEhQcYaxxxV'

export const mockPosts: Post[] = [
  {
    id: 'p1', userId: 'u2', userName: '晨光读书人', avatar: AVATAR_1,
    content: '今天读完了《原子习惯》的第一章，受益匪浅。微小的改变日积月累，终将带来质的飞跃。',
    images: [IMG_1], topic: '# 每日晨读',
    likes: 128, comments: 34, isLiked: false,
    createdAt: new Date(Date.now() - 3600000).toISOString(),
  },
  {
    id: 'p2', userId: 'u3', userName: '健身小达人', avatar: AVATAR_2,
    content: '完成5公里晨跑！出汗的感觉真好。',
    images: [IMG_2], topic: '# 运动健身',
    likes: 256, comments: 42, isLiked: true,
    createdAt: new Date(Date.now() - 10800000).toISOString(),
  },
]
