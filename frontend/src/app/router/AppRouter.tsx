import { Navigate, Route, Routes } from 'react-router-dom';
import { AppLayout } from '../layout/AppLayout';
import { FeedPage } from '@/pages/FeedPage/FeedPage';
import { PostDetailPage } from '@/pages/PostDetailPage/PostDetailPage';
import { UserProfilePage } from '@/pages/UserProfilePage/UserProfilePage';
import { NewPostPage } from '@/pages/NewPostPage/NewPostPage';

export function AppRouter() {
  return (
    <Routes>
      <Route element={<AppLayout />}>
        <Route path="/" element={<FeedPage />} />
        <Route path="/posts/:postId" element={<PostDetailPage />} />
        <Route path="/users/:userId" element={<UserProfilePage />} />
        <Route path="/ask" element={<NewPostPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
